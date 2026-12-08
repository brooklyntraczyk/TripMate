package __ps_5.group_planner.trip.service.itinerary;

import __ps_5.group_planner.account.entity.Account;
import __ps_5.group_planner.group.entity.TripGroup;
import __ps_5.group_planner.itinerary.dto.ItineraryItemDto;
import __ps_5.group_planner.itinerary.entity.ItineraryItem;
import __ps_5.group_planner.itinerary.mapper.ItineraryMapper;
import __ps_5.group_planner.itinerary.repository.ItineraryItemRepository;
import __ps_5.group_planner.itinerary.request.CreateItineraryItemRequest;
import __ps_5.group_planner.itinerary.request.UpdateItineraryItemRequest;
import __ps_5.group_planner.itinerary.service.ItineraryService;
import __ps_5.group_planner.many_to_many_entities.AccountTripGroupRepository;
import __ps_5.group_planner.trip.entity.Trip;
import __ps_5.group_planner.trip.repository.TripRepository;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ItineraryServiceTest {

    @Mock
    private ItineraryItemRepository itineraryItemRepository;

    @Mock
    private TripRepository tripRepository;

    @Mock
    private AccountTripGroupRepository accountTripGroupRepository;

    @Mock
    private ItineraryMapper itineraryMapper;

    @InjectMocks
    private ItineraryService itineraryService;

    private Account owner;
    private TripGroup group;
    private Trip trip;
    private ItineraryItem item;
    private ItineraryItemDto itemDto;

    @BeforeEach
    void setUp() {
        owner = new Account();
        owner.setId(1L);
        owner.setUsername("ownerUser");

        group = new TripGroup();
        group.setId(10L);
        group.setOwner(owner);

        trip = new Trip();
        trip.setId(20L);
        trip.setTripGroup(group);

        item = new ItineraryItem();
        item.setId(30L);
        item.setTitle("Museum");

        itemDto = new ItineraryItemDto();
        itemDto.setId(30L);
        itemDto.setTitle("Museum");
    }

    @Test
    void whenGetItineraryWithoutDate_thenAllItemsAreReturnedInOrder() {
        when(tripRepository.findById(20L)).thenReturn(Optional.of(trip));
        when(itineraryItemRepository.findAllByTripIdOrderByDateAscTimeAsc(20L)).thenReturn(List.of(item));
        when(itineraryMapper.toDto(item)).thenReturn(itemDto);

        assertThat(itineraryService.getItinerary(20L, 1L, null)).containsExactly(itemDto);

        verify(itineraryItemRepository, never()).findAllByTripIdAndDateOrderByTimeAsc(any(), any());
    }

    @Test
    void whenGetItineraryWithDate_thenOnlyThatDayIsQueried() {
        LocalDate day = LocalDate.of(2026, 12, 5);
        when(tripRepository.findById(20L)).thenReturn(Optional.of(trip));
        when(itineraryItemRepository.findAllByTripIdAndDateOrderByTimeAsc(20L, day)).thenReturn(List.of(item));
        when(itineraryMapper.toDto(item)).thenReturn(itemDto);

        assertThat(itineraryService.getItinerary(20L, 1L, day)).hasSize(1);

        verify(itineraryItemRepository, never()).findAllByTripIdOrderByDateAscTimeAsc(any());
    }

    @Test
    void whenGetItineraryForTripWithoutItems_thenReturnEmptyList() {
        when(tripRepository.findById(20L)).thenReturn(Optional.of(trip));
        when(itineraryItemRepository.findAllByTripIdOrderByDateAscTimeAsc(20L)).thenReturn(List.of());

        assertThat(itineraryService.getItinerary(20L, 1L, null)).isEmpty();
    }

    @Test
    void whenGetItineraryTripNotFound_thenThrowEntityNotFound() {
        when(tripRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> itineraryService.getItinerary(99L, 1L, null))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessage("Trip with id 99 was not found");
    }

    @Test
    void whenGetItineraryAsGroupMemberWhoIsNotOwner_thenAllowed() {
        when(tripRepository.findById(20L)).thenReturn(Optional.of(trip));
        when(accountTripGroupRepository.existsByTripGroupIdAndAccountId(10L, 2L)).thenReturn(true);
        when(itineraryItemRepository.findAllByTripIdOrderByDateAscTimeAsc(20L)).thenReturn(List.of());

        assertThat(itineraryService.getItinerary(20L, 2L, null)).isEmpty();
    }

    @Test
    void whenGetItineraryAsOutsider_thenThrowAccessDenied() {
        when(tripRepository.findById(20L)).thenReturn(Optional.of(trip));
        when(accountTripGroupRepository.existsByTripGroupIdAndAccountId(10L, 2L)).thenReturn(false);

        assertThatThrownBy(() -> itineraryService.getItinerary(20L, 2L, null))
                .isInstanceOf(AccessDeniedException.class)
                .hasMessage("You are not a member of this trip's group");
    }

    @Test
    void whenGetItineraryForTripWithoutGroup_thenThrowAccessDenied() {
        Trip orphan = new Trip();
        orphan.setId(21L);
        when(tripRepository.findById(21L)).thenReturn(Optional.of(orphan));

        assertThatThrownBy(() -> itineraryService.getItinerary(21L, 1L, null))
                .isInstanceOf(AccessDeniedException.class)
                .hasMessage("This trip does not belong to a group");
    }

    @Test
    void whenGetItineraryItem_thenReturnDto() {
        when(tripRepository.findById(20L)).thenReturn(Optional.of(trip));
        when(itineraryItemRepository.findByIdAndTripId(30L, 20L)).thenReturn(Optional.of(item));
        when(itineraryMapper.toDto(item)).thenReturn(itemDto);

        assertThat(itineraryService.getItineraryItem(20L, 30L, 1L)).isSameAs(itemDto);
    }

    @Test
    void whenGetItineraryItemNotInTrip_thenThrowEntityNotFound() {
        when(tripRepository.findById(20L)).thenReturn(Optional.of(trip));
        when(itineraryItemRepository.findByIdAndTripId(99L, 20L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> itineraryService.getItineraryItem(20L, 99L, 1L))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessage("Itinerary item with id 99 was not found in this trip");
    }

    @Test
    void whenCreateItineraryItem_thenTripAndCreatorAreSet() {
        CreateItineraryItemRequest request = new CreateItineraryItemRequest();
        request.setTitle("Museum");
        ItineraryItem mapped = new ItineraryItem();
        when(tripRepository.findById(20L)).thenReturn(Optional.of(trip));
        when(itineraryMapper.toEntity(request)).thenReturn(mapped);
        when(itineraryItemRepository.save(mapped)).thenReturn(mapped);
        when(itineraryMapper.toDto(mapped)).thenReturn(itemDto);

        ItineraryItemDto result = itineraryService.createItineraryItem(20L, 1L, "ownerUser", request);

        assertThat(result).isSameAs(itemDto);
        assertThat(mapped.getTrip()).isSameAs(trip);
        assertThat(mapped.getCreatedBy()).isEqualTo("ownerUser");
    }

    @Test
    void whenCreateItineraryItemAsOutsider_thenNothingIsSaved() {
        when(tripRepository.findById(20L)).thenReturn(Optional.of(trip));
        when(accountTripGroupRepository.existsByTripGroupIdAndAccountId(10L, 2L)).thenReturn(false);

        assertThatThrownBy(() -> itineraryService.createItineraryItem(20L, 2L, "intruder", new CreateItineraryItemRequest()))
                .isInstanceOf(AccessDeniedException.class);

        verify(itineraryItemRepository, never()).save(any());
    }

    @Test
    void whenUpdateItineraryItem_thenMapperAppliesChangesAndItemIsSaved() {
        UpdateItineraryItemRequest request = new UpdateItineraryItemRequest();
        request.setTitle("Late museum");
        when(tripRepository.findById(20L)).thenReturn(Optional.of(trip));
        when(itineraryItemRepository.findByIdAndTripId(30L, 20L)).thenReturn(Optional.of(item));
        when(itineraryItemRepository.save(item)).thenReturn(item);
        when(itineraryMapper.toDto(item)).thenReturn(itemDto);

        assertThat(itineraryService.updateItineraryItem(20L, 30L, 1L, request)).isSameAs(itemDto);

        verify(itineraryMapper, times(1)).updateEntityFromRequest(request, item);
    }

    @Test
    void whenUpdateItineraryItemWithBlankTitle_thenThrowIllegalArgument() {
        UpdateItineraryItemRequest request = new UpdateItineraryItemRequest();
        request.setTitle("   ");
        when(tripRepository.findById(20L)).thenReturn(Optional.of(trip));

        assertThatThrownBy(() -> itineraryService.updateItineraryItem(20L, 30L, 1L, request))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("title cannot be blank");

        verify(itineraryItemRepository, never()).save(any());
    }

    @Test
    void whenUpdateItineraryItemWithBlankLocation_thenThrowIllegalArgument() {
        UpdateItineraryItemRequest request = new UpdateItineraryItemRequest();
        request.setLocation("");
        when(tripRepository.findById(20L)).thenReturn(Optional.of(trip));

        assertThatThrownBy(() -> itineraryService.updateItineraryItem(20L, 30L, 1L, request))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("location cannot be blank");
    }

    @Test
    void whenUpdateItineraryItemWithNullFields_thenNullsAreAllowedAndSkippedByMapper() {
        UpdateItineraryItemRequest request = new UpdateItineraryItemRequest();
        when(tripRepository.findById(20L)).thenReturn(Optional.of(trip));
        when(itineraryItemRepository.findByIdAndTripId(30L, 20L)).thenReturn(Optional.of(item));
        when(itineraryItemRepository.save(item)).thenReturn(item);
        when(itineraryMapper.toDto(item)).thenReturn(itemDto);

        assertThat(itineraryService.updateItineraryItem(20L, 30L, 1L, request)).isNotNull();
    }

    @Test
    void whenUpdateItineraryItemNotFound_thenThrowEntityNotFound() {
        when(tripRepository.findById(20L)).thenReturn(Optional.of(trip));
        when(itineraryItemRepository.findByIdAndTripId(99L, 20L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> itineraryService.updateItineraryItem(20L, 99L, 1L, new UpdateItineraryItemRequest()))
                .isInstanceOf(EntityNotFoundException.class);
    }

    @Test
    void whenDeleteItineraryItem_thenItemIsDeleted() {
        when(tripRepository.findById(20L)).thenReturn(Optional.of(trip));
        when(itineraryItemRepository.findByIdAndTripId(30L, 20L)).thenReturn(Optional.of(item));

        itineraryService.deleteItineraryItem(20L, 30L, 1L);

        verify(itineraryItemRepository, times(1)).delete(item);
    }

    @Test
    void whenDeleteItineraryItemAsOutsider_thenThrowAccessDeniedAndKeepItem() {
        when(tripRepository.findById(20L)).thenReturn(Optional.of(trip));
        when(accountTripGroupRepository.existsByTripGroupIdAndAccountId(10L, 2L)).thenReturn(false);

        assertThatThrownBy(() -> itineraryService.deleteItineraryItem(20L, 30L, 2L))
                .isInstanceOf(AccessDeniedException.class);

        verify(itineraryItemRepository, never()).delete(any());
    }

    @Test
    void whenDeleteItineraryItemNotFound_thenThrowEntityNotFound() {
        when(tripRepository.findById(20L)).thenReturn(Optional.of(trip));
        when(itineraryItemRepository.findByIdAndTripId(99L, 20L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> itineraryService.deleteItineraryItem(20L, 99L, 1L))
                .isInstanceOf(EntityNotFoundException.class);
    }
}
