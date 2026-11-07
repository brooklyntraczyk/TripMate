package __ps_5.group_planner.trip.service;

import __ps_5.group_planner.group.entity.TripGroup;
import __ps_5.group_planner.trip.dto.TripDto;
import __ps_5.group_planner.trip.entity.Trip;
import __ps_5.group_planner.trip.mapper.TripMapper;
import __ps_5.group_planner.trip.repository.TripRepository;
import __ps_5.group_planner.trip.request.CreateTripRequest;
import __ps_5.group_planner.trip.request.UpdateTripRequest;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TripService {
    private final TripRepository tripRepository;
    private final TripMapper tripMapper;

    public TripDto getTripById(Long id) throws EntityNotFoundException {
        Trip trip = tripRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Trip with id " + id + " was not found"));
        return convertToDto(trip);
    }

    public List<TripDto> getAllTrips() {
        List<Trip> tripList = tripRepository.findAll();
        return tripList.stream()
                .map(this::convertToDto)
                .toList();
    }

    public List<TripDto> getAllFeaturedTrips() {
        List<Trip> tripList = tripRepository.findAll();
        return tripList.stream()
                .filter(Trip::isFeatured)
                .map(this::convertToDto)
                .toList();
    }

    public List<TripDto> getAllPublicTrips() {
        List<Trip> tripList = tripRepository.findAll();
        return tripList.stream()
                .filter(trip -> trip.getIsPrivate().equalsIgnoreCase("false"))
                .map(this::convertToDto)
                .toList();
    }

    @Transactional
    public void updateTrip(Long id, UpdateTripRequest request, String username) throws EntityNotFoundException {
        Trip trip = tripRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Trip with id " + id + " was not found"));

        verifyTripOwnership(trip, username);

        tripMapper.updateEntityFromRequest(request, trip);
        tripRepository.save(trip);
    }

    @Transactional
    public void setFeaturedTripStatus(Long id, boolean isFeatured) {
        Trip trip = tripRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Trip with id " + id + " was not found"));

        trip.setFeatured(isFeatured);
        tripRepository.save(trip);
    }

    @Transactional
    public void deleteTripById(Long id, String username) throws EntityNotFoundException {
        Trip trip = tripRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Trip with id " + id + " was not found"));

        verifyTripOwnership(trip, username);

        tripRepository.delete(trip);
    }

    private void verifyTripOwnership(Trip trip, String username) {
        TripGroup group = trip.getTripGroup();
        if (group == null || group.getOwner() == null || !group.getOwner().getUsername().equals(username)) {
            throw new AccessDeniedException("You are not authorized to modify or delete this trip");
        }
    }

    public TripDto convertToDto(Trip trip) {
        return tripMapper.toDto(trip);
    }
}