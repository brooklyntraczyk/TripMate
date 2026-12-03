package __ps_5.group_planner.itinerary.service;

import __ps_5.group_planner.group.entity.TripGroup;
import __ps_5.group_planner.itinerary.dto.ItineraryItemDto;
import __ps_5.group_planner.itinerary.entity.ItineraryItem;
import __ps_5.group_planner.itinerary.mapper.ItineraryMapper;
import __ps_5.group_planner.itinerary.repository.ItineraryItemRepository;
import __ps_5.group_planner.itinerary.request.CreateItineraryItemRequest;
import __ps_5.group_planner.itinerary.request.UpdateItineraryItemRequest;
import __ps_5.group_planner.many_to_many_entities.AccountTripGroupRepository;
import __ps_5.group_planner.trip.entity.Trip;
import __ps_5.group_planner.trip.repository.TripRepository;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ItineraryService {
    private final ItineraryItemRepository itineraryItemRepository;
    private final TripRepository tripRepository;
    private final AccountTripGroupRepository accountTripGroupRepository;
    private final ItineraryMapper itineraryMapper;

    @Transactional
    public List<ItineraryItemDto> getItinerary(Long tripId, Long accountId, LocalDate date) throws EntityNotFoundException, AccessDeniedException {
        Trip trip = findTrip(tripId);
        verifyGroupMember(trip, accountId);

        List<ItineraryItem> items = (date == null)
                ? itineraryItemRepository.findAllByTripIdOrderByDateAscTimeAsc(tripId)
                : itineraryItemRepository.findAllByTripIdAndDateOrderByTimeAsc(tripId, date);

        return items.stream()
                .map(itineraryMapper::toDto)
                .toList();
    }

    @Transactional
    public ItineraryItemDto getItineraryItem(Long tripId, Long itemId, Long accountId) throws EntityNotFoundException, AccessDeniedException {
        Trip trip = findTrip(tripId);
        verifyGroupMember(trip, accountId);

        return itineraryMapper.toDto(findItem(tripId, itemId));
    }

    @Transactional
    public ItineraryItemDto createItineraryItem(Long tripId, Long accountId, String username, CreateItineraryItemRequest request)
            throws EntityNotFoundException, AccessDeniedException {
        Trip trip = findTrip(tripId);
        verifyGroupMember(trip, accountId);

        ItineraryItem item = itineraryMapper.toEntity(request);
        item.setTrip(trip);
        item.setCreatedBy(username);
        return itineraryMapper.toDto(itineraryItemRepository.save(item));
    }

    @Transactional
    public ItineraryItemDto updateItineraryItem(Long tripId, Long itemId, Long accountId, UpdateItineraryItemRequest request)
            throws EntityNotFoundException, AccessDeniedException, IllegalArgumentException {
        Trip trip = findTrip(tripId);
        verifyGroupMember(trip, accountId);

        if (request.getTitle() != null && request.getTitle().isBlank()) {
            throw new IllegalArgumentException("title cannot be blank");
        }
        if (request.getLocation() != null && request.getLocation().isBlank()) {
            throw new IllegalArgumentException("location cannot be blank");
        }

        ItineraryItem item = findItem(tripId, itemId);
        itineraryMapper.updateEntityFromRequest(request, item);
        return itineraryMapper.toDto(itineraryItemRepository.save(item));
    }

    @Transactional
    public void deleteItineraryItem(Long tripId, Long itemId, Long accountId) throws EntityNotFoundException, AccessDeniedException {
        Trip trip = findTrip(tripId);
        verifyGroupMember(trip, accountId);

        itineraryItemRepository.delete(findItem(tripId, itemId));
    }

    private Trip findTrip(Long tripId) {
        return tripRepository.findById(tripId)
                .orElseThrow(() -> new EntityNotFoundException("Trip with id " + tripId + " was not found"));
    }

    private ItineraryItem findItem(Long tripId, Long itemId) {
        return itineraryItemRepository.findByIdAndTripId(itemId, tripId)
                .orElseThrow(() -> new EntityNotFoundException("Itinerary item with id " + itemId + " was not found in this trip"));
    }

    private void verifyGroupMember(Trip trip, Long accountId) {
        TripGroup group = trip.getTripGroup();
        if (group == null) {
            throw new AccessDeniedException("This trip does not belong to a group");
        }
        boolean isOwner = group.getOwner() != null && group.getOwner().getId().equals(accountId);
        if (!isOwner && !accountTripGroupRepository.existsByTripGroupIdAndAccountId(group.getId(), accountId)) {
            throw new AccessDeniedException("You are not a member of this trip's group");
        }
    }
}