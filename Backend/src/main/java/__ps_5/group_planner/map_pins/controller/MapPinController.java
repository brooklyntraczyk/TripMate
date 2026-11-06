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
import org.springframework.security.access.AccessDeniedException;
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
    @Operation(summary = "Get map pin by ID", description = "Retrieves a map pin given a map pin ID")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200",
                    description = "Map pin found",
                    content = @Content(schema = @Schema(implementation = MapPinDto.class))
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Map pin not found")
    })
    public ResponseEntity<ApiResponse> getMapPinById(@PathVariable Long id) {
        try {
            MapPinDto pin = mapPinService.getMapPinById(id);
            return ResponseEntity.ok(new ApiResponse("Map pin successfully found", pin));
        } catch (EntityNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiResponse(e.getMessage(), null));
        }
    }

    @GetMapping("/all")
    @Operation(summary = "Get all map pins", description = "Retrieves all map pins in database")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200",
                    description = "All map pins found",
                    content = @Content(schema = @Schema(implementation = MapPinDto.class, type = "array"))
            )
    })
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

    @GetMapping("/my-pins")
    @PreAuthorize("hasRole('GUIDE')")
    @Operation(summary = "Get current guide's map pins", description = "Retrieves all map pins created by the guide")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200",
                    description = "Map pins found",
                    content = @Content(schema = @Schema(implementation = MapPinDto.class, type = "array"))
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Access denied (GUIDE role required)")
    })
    public ResponseEntity<ApiResponse> getMyMapPins(@AuthenticationPrincipal AccountDetails currentUser) {
        List<MapPinDto> pins = mapPinService.getPinsByGuideId(currentUser.getId());
        return ResponseEntity.ok(new ApiResponse("Map pins found", pins));
    }

    @PostMapping
    @PreAuthorize("hasRole('GUIDE')")
    @Operation(summary = "Create a map pin", description = "Given a map pin request and the user is a GUIDE, create a map pin")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200",
                    description = "Map pin created",
                    content = @Content(schema = @Schema(type = "integer", format = "int64", description = "Created Map Pin ID"))
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Account not found"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Access denied (GUIDE role required)")
    })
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
    @Operation(summary = "Update map pin", description = "Given a map pin id, an update request body, and the user owns the map pin, update the map pin")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Map pin updated"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Map pin not found"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "You are not the owner of this map pin or lack GUIDE role")
    })
    public ResponseEntity<ApiResponse> updateMapPin(
            @PathVariable Long id,
            @Valid @RequestBody UpdateMapPinRequest request,
            @AuthenticationPrincipal AccountDetails currentUser) {
        try {
            mapPinService.updateMapPin(id, currentUser.getUsername(), request);
            return ResponseEntity.ok(new ApiResponse("Map pin with id " + id + " was successfully updated", null));
        } catch (EntityNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiResponse(e.getMessage(), null));
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiResponse(e.getMessage(), null));
        }
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete map pin by ID", description = "Given the map pin ID and the user owns the map pin, delete the map pin")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Map pin deleted"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Map pin not found"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "You are not the owner of this map pin")
    })
    public ResponseEntity<ApiResponse> deleteMapPin(
            @PathVariable Long id,
            @AuthenticationPrincipal AccountDetails currentUser
    ) {
        try {
            mapPinService.deleteMapPinById(id, currentUser.getUsername());
            return ResponseEntity.ok(new ApiResponse("Map pin with id " + id + " was successfully removed", null));
        } catch (EntityNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiResponse(e.getMessage(), null));
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiResponse(e.getMessage(), null));
        }
    }
}
