package __ps_5.group_planner.trip.service;

import __ps_5.group_planner.trip.dto.TripDto;
import __ps_5.group_planner.trip.entity.Trip;
import __ps_5.group_planner.trip.mapper.TripMapper;
import __ps_5.group_planner.trip.repository.TripRepository;
import __ps_5.group_planner.trip.request.CreateTripRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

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

    @BeforeEach
    void setUp() {
        mockTrip = new Trip();
        mockTripDto = new TripDto();
    }

    @Test
    void testGetTripById() {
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
    void testGetAllTrips() {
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
    void testCreateTrip() {
        CreateTripRequest request = new CreateTripRequest();
        when(tripMapper.toEntity(request)).thenReturn(mockTrip);

        tripService.createTrip(request);

        verify(tripMapper, times(1)).toEntity(request);
        verify(tripRepository, times(1)).save(mockTrip);
    }

//    @Test
//    void testDeleteByTripId() {
//        Long id = 1L;
//
//        tripService.deleteTripById(id);
//
//        verify(tripRepository, times(1)).deleteById(id);
//    }

    @Test
    void testConvertToDto() {
        when(tripMapper.toDto(mockTrip)).thenReturn(mockTripDto);

        TripDto result = tripService.convertToDto(mockTrip);

        assertNotNull(result);
        assertEquals(mockTripDto, result);
        verify(tripMapper, times(1)).toDto(mockTrip);
    }
}
