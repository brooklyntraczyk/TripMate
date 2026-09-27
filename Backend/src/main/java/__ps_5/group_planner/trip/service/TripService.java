package __ps_5.group_planner.trip.service;

import __ps_5.group_planner.trip.dto.TripDto;
import __ps_5.group_planner.trip.entity.Trip;
import __ps_5.group_planner.trip.mapper.TripMapper;
import __ps_5.group_planner.trip.repository.TripRepository;
import __ps_5.group_planner.trip.request.CreateTripRequest;
import __ps_5.group_planner.trip.request.UpdateTripRequest;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TripService {
    private final TripRepository tripRepository;
    private final TripMapper tripMapper;

    public TripDto getTripById(Long id) throws EntityNotFoundException {
        Trip trip = tripRepository.getReferenceById(id);
        return convertToDto(trip);
    }

    public List<TripDto> getAllTrips() {
        List<Trip> tripList = tripRepository.findAll();
        return tripList.stream()
                .map(this::convertToDto)
                .toList();
    }

    public void updateTrip(Long id, UpdateTripRequest request) throws EntityNotFoundException {
        Trip trip = tripRepository.getReferenceById(id);
        tripMapper.updateEntityFromRequest(request, trip);
        tripRepository.save(trip);
    }

    public void createTrip(CreateTripRequest request) {
        Trip trip = tripMapper.toEntity(request);
        tripRepository.save(trip);
    }

    public void deleteTripById(Long id) {
        tripRepository.deleteById(id);
    }

    public TripDto convertToDto(Trip trip) {
        return tripMapper.toDto(trip);
    }
}
