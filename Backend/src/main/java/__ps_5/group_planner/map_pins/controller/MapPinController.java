package __ps_5.group_planner.map_pins.controller;

import __ps_5.group_planner.account.security.accounts.AccountDetails;
import __ps_5.group_planner.map_pins.dto.MapPinDto;
import __ps_5.group_planner.map_pins.request.CreateMapPinRequest;
import __ps_5.group_planner.map_pins.request.UpdateMapPinRequest;
import __ps_5.group_planner.map_pins.service.MapPinService;
import __ps_5.group_planner.response.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/map-pin")
@Tag(name = "Map Pin Controller", description = "Endpoints for managing map pins")
public class MapPinController {
    private final MapPinService mapPinService;

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse> getMapPinById(@PathVariable Long id) {
        try {
            MapPinDto pin = mapPinService.getMapPinById(id);
            return ResponseEntity.ok(new ApiResponse("Map pin successfully found", pin));
        } catch (EntityNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiResponse(e.getMessage(), null));
        }
    }

    @GetMapping("/all")
    public ResponseEntity<ApiResponse> getAllMapPins() {
        List<MapPinDto> pins = mapPinService.getAllPins();
        return ResponseEntity.ok(new ApiResponse("All map pins were found", pins));
    }

    @GetMapping("/nearby")
    @Operation(summary = "Get nearby map pins", description = "Given latitude, longitude, and radius (in miles), grab all nearby map pins")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200",
                    description = "Map pins found!",
                    content = @Content(schema = @Schema(implementation = MapPinDto.class)))
    })
    public ResponseEntity<ApiResponse> getPinsWithinRadius(
            @RequestParam double latitude,
            @RequestParam double longitude,
            @RequestParam double radius
    ) {
        List<MapPinDto> pins = mapPinService.getPinsWithinRadius(latitude, longitude, radius);
        return ResponseEntity.ok(new ApiResponse("Nearby map pins successfully found", pins));
    }

    @GetMapping("/nearby/category/{category}")
    @Operation(summary = "Get nearby map pins and filter by category", description = "Given latitude, longitude, and radius (in miles), grab all nearby map pins and filter by category")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200",
                    description = "Map pins found!",
                    content = @Content(schema = @Schema(implementation = MapPinDto.class)))
    })
    public ResponseEntity<ApiResponse> getNearbyPinsByCategory(
            @PathVariable String category,
            @RequestParam double latitude,
            @RequestParam double longitude,
            @RequestParam double radius
    ) {
        List<MapPinDto> pins = mapPinService.getPinsWithinRadiusAndCategory(category, latitude, longitude, radius);
        return ResponseEntity.ok(new ApiResponse("Nearby map pins with category " + category + " were found", pins));
    }

    @PostMapping
    @PreAuthorize("hasRole('GUIDE')")
    public ResponseEntity<ApiResponse> createMapPin(
            @Valid @RequestBody CreateMapPinRequest request,
            @AuthenticationPrincipal AccountDetails currentUser) {
        try {
            Long pinId = mapPinService.createMapPin(currentUser.getId(), request);
            return ResponseEntity.ok(new ApiResponse("Map pin successfully created", pinId));
        } catch (EntityNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiResponse(e.getMessage(), null));
        }
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('GUIDE')")
    public ResponseEntity<ApiResponse> updateMapPin(
            @PathVariable Long id,
            @Valid @RequestBody UpdateMapPinRequest request,
            @AuthenticationPrincipal AccountDetails currentUser) {
        try {
            mapPinService.updateMapPin(id, currentUser.getUsername(), request);
            return ResponseEntity.ok(new ApiResponse("Map pin with id " + id + " was successfully updated", null));
        } catch (EntityNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiResponse(e.getMessage(), null));
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse> deleteMapPin(
            @PathVariable Long id,
            @AuthenticationPrincipal AccountDetails currentUser
    ) {
        try {
            mapPinService.deleteMapPinById(id, currentUser.getUsername());
            return ResponseEntity.ok(new ApiResponse("Map pin with id " + id + " was successfully removed", null));
        } catch (EntityNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiResponse(e.getMessage(), null));
        }
    }
}
