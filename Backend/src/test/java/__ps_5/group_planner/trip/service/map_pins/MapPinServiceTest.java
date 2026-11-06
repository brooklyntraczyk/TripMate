package __ps_5.group_planner.trip.service.map_pins;

import __ps_5.group_planner.account.entity.Account;
import __ps_5.group_planner.account.repository.AccountRepository;
import __ps_5.group_planner.map_pins.dto.MapPinDto;
import __ps_5.group_planner.map_pins.entity.MapPin;
import __ps_5.group_planner.map_pins.mapper.MapPinMapper;
import __ps_5.group_planner.map_pins.repository.MapPinRepository;
import __ps_5.group_planner.map_pins.request.CreateMapPinRequest;
import __ps_5.group_planner.map_pins.request.UpdateMapPinRequest;
import __ps_5.group_planner.map_pins.service.MapPinService;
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
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class MapPinServiceTest {

    @Mock
    private MapPinRepository mapPinRepository;
    @Mock
    private MapPinMapper mapPinMapper;
    @Mock
    private AccountRepository accountRepository;

    @InjectMocks
    private MapPinService mapPinService;

    private MapPin mockPin;
    private MapPinDto mockPinDto;
    private Account mockAccount;

    @BeforeEach
    void setUp() {
        mockAccount = new Account();
        mockAccount.setId(1L);
        mockAccount.setUsername("pinCreator");

        mockPin = new MapPin();
        mockPin.setId(10L);
        mockPin.setCreator(mockAccount);

        mockPinDto = new MapPinDto();
    }

    @Test
    void whenGetMapPinByIdSuccess_thenReturnMapPinDto() {
        Long id = 10L;
        when(mapPinRepository.findById(id)).thenReturn(Optional.of(mockPin));
        when(mapPinMapper.toDto(mockPin)).thenReturn(mockPinDto);

        MapPinDto result = mapPinService.getMapPinById(id);

        assertNotNull(result);
        assertEquals(mockPinDto, result);
        verify(mapPinRepository, times(1)).findById(id);
        verify(mapPinMapper, times(1)).toDto(mockPin);
    }

    @Test
    void whenGetMapPinByIdNotFound_thenThrowNotFound() {
        Long id = 10L;
        when(mapPinRepository.findById(id)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> mapPinService.getMapPinById(id));
        verify(mapPinRepository, times(1)).findById(id);
        verifyNoInteractions(mapPinMapper);
    }

    @Test
    void whenGetAllPinsSuccess_thenReturnAllPins() {
        when(mapPinRepository.findAll()).thenReturn(List.of(mockPin));
        when(mapPinMapper.toDto(mockPin)).thenReturn(mockPinDto);

        List<MapPinDto> result = mapPinService.getAllPins();

        assertNotNull(result);
        assertEquals(1, result.size());
        verify(mapPinRepository, times(1)).findAll();
        verify(mapPinMapper, times(1)).toDto(mockPin);
    }

    @Test
    void whenGetPinsWithinRadiusSuccess_thenReturnPinsList() {
        double lat = 40.0;
        double lon = -74.0;
        double radius = 5.0;

        when(mapPinRepository.findPinsWithinRadius(lat, lon, radius)).thenReturn(List.of(mockPin));
        when(mapPinMapper.toDto(mockPin)).thenReturn(mockPinDto);

        List<MapPinDto> result = mapPinService.getPinsWithinRadius(lat, lon, radius);

        assertNotNull(result);
        assertEquals(1, result.size());
        verify(mapPinRepository, times(1)).findPinsWithinRadius(lat, lon, radius);
        verify(mapPinMapper, times(1)).toDto(mockPin);
    }

    @Test
    void whenGetPinsWithinRadiusAndCategorySuccess_thenReturnPinsList() {
        String category = "Restaurant";
        double lat = 40.0;
        double lon = -74.0;
        double radius = 5.0;

        when(mapPinRepository.findPinsWithinRadiusAndCategory(lat, lon, radius, category)).thenReturn(List.of(mockPin));
        when(mapPinMapper.toDto(mockPin)).thenReturn(mockPinDto);

        List<MapPinDto> result = mapPinService.getPinsWithinRadiusAndCategory(category, lat, lon, radius);

        assertNotNull(result);
        assertEquals(1, result.size());
        verify(mapPinRepository, times(1)).findPinsWithinRadiusAndCategory(lat, lon, radius, category);
        verify(mapPinMapper, times(1)).toDto(mockPin);
    }

    @Test
    void whenCreateMapPinSuccess_thenReturnPinId() {
        Long guideId = 1L;
        CreateMapPinRequest request = new CreateMapPinRequest();

        when(accountRepository.findById(guideId)).thenReturn(Optional.of(mockAccount));
        when(mapPinMapper.toEntity(request)).thenReturn(mockPin);
        when(mapPinRepository.save(mockPin)).thenReturn(mockPin);

        Long resultId = mapPinService.createMapPin(guideId, request);

        assertNotNull(resultId);
        assertEquals(mockPin.getId(), resultId);
        verify(accountRepository, times(1)).findById(guideId);
        verify(mapPinMapper, times(1)).toEntity(request);
        verify(mapPinRepository, times(1)).save(mockPin);
    }

    @Test
    void whenCreateMapPinCreatorNotFound_thenThrowNotFound() {
        Long guideId = 1L;
        CreateMapPinRequest request = new CreateMapPinRequest();

        when(accountRepository.findById(guideId)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> mapPinService.createMapPin(guideId, request));
        verify(accountRepository, times(1)).findById(guideId);
        verifyNoInteractions(mapPinMapper, mapPinRepository);
    }

    @Test
    void whenUpdateMapPinSuccess_thenUpdateAndSave() {
        Long id = 10L;
        String username = "pinCreator";
        UpdateMapPinRequest request = new UpdateMapPinRequest();

        when(mapPinRepository.findById(id)).thenReturn(Optional.of(mockPin));

        mapPinService.updateMapPin(id, username, request);

        verify(mapPinRepository, times(1)).findById(id);
        verify(mapPinMapper, times(1)).updateEntityFromRequest(request, mockPin);
        verify(mapPinRepository, times(1)).save(mockPin);
    }

    @Test
    void whenUpdateMapPinNotFound_thenThrowNotFound() {
        Long id = 10L;
        String username = "pinCreator";
        UpdateMapPinRequest request = new UpdateMapPinRequest();

        when(mapPinRepository.findById(id)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> mapPinService.updateMapPin(id, username, request));
        verify(mapPinRepository, times(1)).findById(id);
        verifyNoInteractions(mapPinMapper);
        verify(mapPinRepository, never()).save(any());
    }

    @Test
    void whenUpdateMapPinAccessDenied_thenThrowAccessDenied() {
        Long id = 10L;
        String username = "unauthorizedUser";
        UpdateMapPinRequest request = new UpdateMapPinRequest();

        when(mapPinRepository.findById(id)).thenReturn(Optional.of(mockPin));

        assertThrows(AccessDeniedException.class, () -> mapPinService.updateMapPin(id, username, request));
        verify(mapPinRepository, times(1)).findById(id);
        verifyNoInteractions(mapPinMapper);
        verify(mapPinRepository, never()).save(any());
    }

    @Test
    void whenDeleteMapPinByIdSuccess_thenDeletePin() {
        Long id = 10L;
        String username = "pinCreator";

        when(mapPinRepository.findById(id)).thenReturn(Optional.of(mockPin));

        mapPinService.deleteMapPinById(id, username);

        verify(mapPinRepository, times(1)).findById(id);
        verify(mapPinRepository, times(1)).delete(mockPin);
    }

    @Test
    void whenDeleteMapPinByIdNotFound_thenThrowNotFound() {
        Long id = 10L;
        String username = "pinCreator";

        when(mapPinRepository.findById(id)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> mapPinService.deleteMapPinById(id, username));
        verify(mapPinRepository, times(1)).findById(id);
        verify(mapPinRepository, never()).delete(any());
    }

    @Test
    void whenDeleteMapPinByIdAccessDenied_thenThrowAccessDenied() {
        Long id = 10L;
        String username = "unauthorizedUser";

        when(mapPinRepository.findById(id)).thenReturn(Optional.of(mockPin));

        assertThrows(AccessDeniedException.class, () -> mapPinService.deleteMapPinById(id, username));
        verify(mapPinRepository, times(1)).findById(id);
        verify(mapPinRepository, never()).delete(any());
    }

    @Test
    void whenConvertToDto_thenReturnDto() {
        when(mapPinMapper.toDto(mockPin)).thenReturn(mockPinDto);

        MapPinDto result = mapPinService.convertToDto(mockPin);

        assertNotNull(result);
        assertEquals(mockPinDto, result);
        verify(mapPinMapper, times(1)).toDto(mockPin);
    }
}