package __ps_5.group_planner.trip.service;

import __ps_5.group_planner.trip.dto.TripDto;
import __ps_5.group_planner.trip.entity.Trip;
import __ps_5.group_planner.trip.repository.TripRepository;
import __ps_5.group_planner.trip.request.CreateTripRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

// Trip service

@Service
@RequiredArgsConstructor
public class TripService {
    private final TripRepository tripRepository;

    public TripDto getTripById(Long id) {
        Trip trip = tripRepository.getReferenceById(id);
        return convertToDto(trip);
    }

    public void updateTrip(CreateTripRequest request) {
        createTrip(request);
    }

    public void createTrip(CreateTripRequest request) {
        Trip trip = new Trip();
        trip.setLocation(request.getLocation());
        trip.setDates(request.getDates());
        trip.setTripName(request.getTripName());
        trip.setMaxPeople(request.getMaxPeople());
        trip.setDescription(request.getDescription());
        trip.setPrivate(request.isPrivate());
        trip.setInviteCode(request.getInviteCode());
        trip.setActivities(request.getActivities());
        tripRepository.save(trip);
    }

    public void deleteTripById(Long id) {
        tripRepository.deleteById(id);
    }

    public TripDto convertToDto(Trip trip) {
        TripDto dto = new TripDto();
        dto.setLocation(trip.getLocation());
        dto.setDates(trip.getDates());
        dto.setMaxPeople(trip.getMaxPeople());
        dto.setDescription(trip.getDescription());
        dto.setPrivate(trip.isPrivate());
        dto.setInviteCode(trip.getInviteCode());
        dto.setActivities(trip.getActivities());
        dto.setGroupPicture(trip.getGroupPicture());
        dto.setAccounts(trip.getAccounts());
        return dto;
    }
}
