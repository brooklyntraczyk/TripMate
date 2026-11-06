package __ps_5.group_planner.trip.service.trip;

import __ps_5.group_planner.account.entity.Account;
import __ps_5.group_planner.group.entity.TripGroup;
import __ps_5.group_planner.trip.dto.TripDto;
import __ps_5.group_planner.trip.entity.Trip;
import __ps_5.group_planner.trip.mapper.TripMapper;
import __ps_5.group_planner.trip.repository.TripRepository;
import __ps_5.group_planner.trip.request.UpdateTripRequest;
import __ps_5.group_planner.trip.service.TripService;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class TripServiceTest {

    @Mock
    private TripRepository tripRepository;
    @Mock
    private TripMapper tripMapper;
    @InjectMocks
    private TripService tripService;

    private Trip mockTrip;
    private TripDto mockTripDto;
    private TripGroup mockGroup;
    private Account mockAccount;

    @BeforeEach
    void setUp() {
        mockTrip = new Trip();
        mockTripDto = new TripDto();

        mockAccount = new Account();
        mockAccount.setUsername("testUser");

        mockGroup = new TripGroup();
        mockGroup.setOwner(mockAccount);

        mockTrip.setTripGroup(mockGroup);
    }

    @Test
    void whenGetTripByIdSuccess_thenReturnTrip() {
        Long id = 1L;

        when(tripRepository.findById(id)).thenReturn(Optional.of(mockTrip));
        when(tripMapper.toDto(mockTrip)).thenReturn(mockTripDto);

        TripDto result = tripService.getTripById(id);

        assertNotNull(result);
        assertEquals(mockTripDto, result);

        verify(tripRepository, times(1)).findById(id);
        verify(tripMapper, times(1)).toDto(mockTrip);
    }

    @Test
    void whenGetTripById_thenNotFound() {
        Long id = 1L;
        when(tripRepository.findById(id)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> tripService.getTripById(id));
        verify(tripRepository, times(1)).findById(id);
        verifyNoInteractions(tripMapper);
    }

    @Test
    void whenGetAllTrips_thenReturnAllTrips() {
        List<Trip> trips = List.of(mockTrip, new Trip());
        when(tripRepository.findAll()).thenReturn(trips);
        when(tripMapper.toDto(any(Trip.class))).thenReturn(mockTripDto);

        List<TripDto> result = tripService.getAllTrips();

        assertNotNull(result);
        assertEquals(2, result.size());
        verify(tripRepository, times(1)).findAll();
        verify(tripMapper, times(2)).toDto(any(Trip.class));
    }

    @Test
    void whenCovertToDto_thenReturnDto() {
        when(tripMapper.toDto(mockTrip)).thenReturn(mockTripDto);

        TripDto result = tripService.convertToDto(mockTrip);

        assertNotNull(result);
        assertEquals(mockTripDto, result);
        verify(tripMapper, times(1)).toDto(mockTrip);
    }

    @Test
    void whenEditTripField_thenUpdateTrip() {
        Long id = 1L;
        UpdateTripRequest request = new UpdateTripRequest();
        String username = "testUser";

        when(tripRepository.findById(id)).thenReturn(Optional.of(mockTrip));

        tripService.updateTrip(id, request, username);

        verify(tripRepository, times(1)).findById(id);
        verify(tripMapper, times(1)).updateEntityFromRequest(request, mockTrip);
        verify(tripRepository, times(1)).save(mockTrip);
    }

    @Test
    void whenUpdateTripNotFound_thenThrowNotFound() {
        Long id = 1L;
        UpdateTripRequest request = new UpdateTripRequest();
        String username = "testUser";

        when(tripRepository.findById(id)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> tripService.updateTrip(id, request, username));
        verify(tripRepository, times(1)).findById(id);
        verifyNoMoreInteractions(tripMapper, tripRepository);
    }

    @Test
    void whenUpdateTripAccessDenied_thenThrowAccessDenied() {
        Long id = 1L;
        UpdateTripRequest request = new UpdateTripRequest();
        String username = "wrongUser";

        when(tripRepository.findById(id)).thenReturn(Optional.of(mockTrip));

        assertThrows(AccessDeniedException.class, () -> tripService.updateTrip(id, request, username));
        verify(tripRepository, times(1)).findById(id);
        verify(tripMapper, never()).updateEntityFromRequest(any(), any());
        verify(tripRepository, never()).save(any());
    }

    @Test
    void whenTripDeleted_thenDeletionSuccess() {
        Long id = 1L;
        String username = "testUser";

        when(tripRepository.findById(id)).thenReturn(Optional.of(mockTrip));

        tripService.deleteTripById(id, username);

        verify(tripRepository, times(1)).findById(id);
        verify(tripRepository, times(1)).delete(mockTrip);
    }

    @Test
    void whenDeleteByIdNotFound_thenThrowNotFound() {
        Long id = 1L;
        String username = "testUser";

        when(tripRepository.findById(id)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> tripService.deleteTripById(id, username));
        verify(tripRepository, times(1)).findById(id);
        verify(tripRepository, never()).delete(any());
    }

    @Test
    void whenDeleteByIdDeniedAccess_thenThrowDeniedAccess() {
        Long id = 1L;
        String username = "testUser";
        mockTrip.setTripGroup(null);

        when(tripRepository.findById(id)).thenReturn(Optional.of(mockTrip));

        assertThrows(AccessDeniedException.class, () -> tripService.deleteTripById(id, username));
        verify(tripRepository, times(1)).findById(id);
        verify(tripRepository, never()).delete(any());
    }
}