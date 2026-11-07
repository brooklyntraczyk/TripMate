package __ps_5.group_planner.trip.controller;

import __ps_5.group_planner.account.security.accounts.AccountDetails;
import __ps_5.group_planner.response.ApiResponse;
import __ps_5.group_planner.trip.dto.TripDto;
import __ps_5.group_planner.trip.request.CreateTripRequest;
import __ps_5.group_planner.trip.request.UpdateTripRequest;
import __ps_5.group_planner.trip.service.TripService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.persistence.EntityNotFoundException;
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
@RequestMapping("/trip")
@Tag(name = "Trip Controller", description = "Endpoints for managing trips")
public class TripController {
    private final TripService tripService;

    @GetMapping("/{id}")
    @Operation(summary = "Get trip by ID", description = "Retrieves the account by it's unique ID.")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200",
                    description = "Trip found",
                    content = @Content(schema = @Schema(implementation = TripDto.class))
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Trip not found")
    })
    public ResponseEntity<ApiResponse> getTripById(@PathVariable Long id) {
        try {
            TripDto dto = tripService.getTripById(id);
            return ResponseEntity.ok(new ApiResponse("Trip was found!", dto));
        } catch (EntityNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new ApiResponse(e.getMessage(), null));
        }
    }

    @GetMapping("/all")
    @Operation(summary = "Get all available trips", description = "Retrieves all available trips.")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200",
                    description = "All trips returned",
                    content = @Content(schema = @Schema(implementation = TripDto.class, type = "array"))
            )
    })
    public ResponseEntity<ApiResponse> getAllTrips() {
        List<TripDto> dtos = tripService.getAllTrips();
        return ResponseEntity.ok(new ApiResponse("All trips successfully found!", dtos));
    }

    @GetMapping("/all-featured")
    @Operation(summary = "Get all available featured trips", description = "Retrieves all available featured trips.")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200",
                    description = "All featured trips returned",
                    content = @Content(schema = @Schema(implementation = TripDto.class, type = "array"))
            )
    })
    public ResponseEntity<ApiResponse> getAllFeaturedTrips() {
        List<TripDto> dtos = tripService.getAllFeaturedTrips();
        return ResponseEntity.ok(new ApiResponse("All featured trips successfully found!", dtos));
    }

    @GetMapping("/all-public")
    @Operation(summary = "Get all available public trips", description = "Retrieves all available public trips.")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200",
                    description = "All public trips returned",
                    content = @Content(schema = @Schema(implementation = TripDto.class, type = "array"))
            )
    })
    public ResponseEntity<ApiResponse> getAllPublicTrips() {
        List<TripDto> dtos = tripService.getAllPublicTrips();
        return ResponseEntity.ok(new ApiResponse("All public trips successfully found!", dtos));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update a trip", description = "Update a trip given an ID and a request body.")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Trip updated"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Trip not found"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "You don't have access to edit this trip")
    })
    public ResponseEntity<ApiResponse> updateTrip(@PathVariable Long id,
                                                  @RequestBody UpdateTripRequest request,
                                                  @AuthenticationPrincipal AccountDetails currentUser) {
        try {
            tripService.updateTrip(id, request, currentUser.getUsername());
            return ResponseEntity.ok(new ApiResponse("Update trip success!", null));
        } catch (EntityNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiResponse(e.getMessage(), null));
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiResponse(e.getMessage(), null));
        }
    }

    @PatchMapping("/{id}/set-is-featured")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse> setTripToFeatured(
            @PathVariable Long id,
            @RequestParam boolean isFeatured
    ) {
        try {
            tripService.setFeaturedTripStatus(id, isFeatured);
            return ResponseEntity.ok(new ApiResponse("trip's feature status was successfully updated", null));
        } catch (EntityNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiResponse(e.getMessage(), null));
        }
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete trip by ID", description = "Deletes a trip given an ID.")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Trip deleted"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Trip not found"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "You don't have access to delete this trip")
    })
    public ResponseEntity<ApiResponse> deleteTripById(@PathVariable Long id,
                                                      @AuthenticationPrincipal AccountDetails currentUser) {
        try {
            tripService.deleteTripById(id, currentUser.getUsername());
            return ResponseEntity.ok(new ApiResponse("Trip with id " + id + " was successfully deleted", null));
        } catch (EntityNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiResponse(e.getMessage(), null));
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiResponse(e.getMessage(), null));
        }
    }
}
