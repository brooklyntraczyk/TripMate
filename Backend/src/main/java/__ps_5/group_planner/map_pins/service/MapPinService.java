package __ps_5.group_planner.map_pins.service;

import __ps_5.group_planner.account.entity.Account;
import __ps_5.group_planner.account.repository.AccountRepository;
import __ps_5.group_planner.map_pins.dto.MapPinDto;
import __ps_5.group_planner.map_pins.entity.MapPin;
import __ps_5.group_planner.map_pins.mapper.MapPinMapper;
import __ps_5.group_planner.map_pins.repository.MapPinRepository;
import __ps_5.group_planner.map_pins.request.CreateMapPinRequest;
import __ps_5.group_planner.map_pins.request.UpdateMapPinRequest;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class MapPinService {
    private final MapPinRepository mapPinRepository;
    private final MapPinMapper mapPinMapper;
    private final AccountRepository accountRepository;

    public MapPinDto getMapPinById(Long id) {
        MapPin pin = mapPinRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Map pin with id " + id + " was not found"));
        return mapPinMapper.toDto(pin);
    }

    public List<MapPinDto> getAllPins() {
        List<MapPin> pins = mapPinRepository.findAll();
        return pins.stream().map(this::convertToDto).toList();
    }

    public List<MapPinDto> getPinsWithinRadius(double latitude, double longitude, double radius) {
        List<MapPin> pins = mapPinRepository.findPinsWithinRadius(latitude, longitude, radius);
        return pins.stream().map(this::convertToDto).toList();
    }

    public List<MapPinDto> getPinsWithinRadiusAndCategory(String category, double latitude, double longitude, double radius) {
        List<MapPin> pins = mapPinRepository.findPinsWithinRadiusAndCategory(latitude, longitude, radius, category);
        return pins.stream().map(this::convertToDto).toList();
    }

    public List<MapPinDto> getPinsByGuideId(Long guideId) {
        if (!accountRepository.existsById(guideId)) {
            throw new EntityNotFoundException("Guide with id " + guideId + " was not found");
        }

        List<MapPin> pins = mapPinRepository.findByCreatorId(guideId);
        return pins.stream().map(this::convertToDto).toList();
    }

    @Transactional
    public Long createMapPin(Long guideId, CreateMapPinRequest request) {
        Account creator = accountRepository.findById(guideId)
                .orElseThrow(() -> new EntityNotFoundException("Guide with id " + guideId + " was not found"));

        MapPin pin = mapPinMapper.toEntity(request);
        pin.setCreator(creator);
        mapPinRepository.save(pin);
        return pin.getId();
    }

    @Transactional
    public void updateMapPin(Long id, String username, UpdateMapPinRequest request) throws EntityNotFoundException {
        MapPin pin = mapPinRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Map pin with id " + id + " was not found"));

        verifyPinOwnership(pin, username);

        mapPinMapper.updateEntityFromRequest(request, pin);
        mapPinRepository.save(pin);
    }

    @Transactional
    public void deleteMapPinById(Long id, String username) {
        MapPin pin = mapPinRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Map pin with id " + id + " was not found"));

        verifyPinOwnership(pin, username);

        mapPinRepository.delete(pin);
    }

    private void verifyPinOwnership(MapPin pin, String username) {
        if (!pin.getCreator().getUsername().equals(username)) {
            throw new AccessDeniedException("You are not authorized to modify or delete this map pin");
        }
    }

    public MapPinDto convertToDto(MapPin pin) {
        return mapPinMapper.toDto(pin);
    }
}
