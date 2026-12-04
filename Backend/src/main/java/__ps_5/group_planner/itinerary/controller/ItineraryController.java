package __ps_5.group_planner.itinerary.controller;

import __ps_5.group_planner.account.security.accounts.AccountDetails;
import __ps_5.group_planner.itinerary.dto.ItineraryItemDto;
import __ps_5.group_planner.itinerary.request.CreateItineraryItemRequest;
import __ps_5.group_planner.itinerary.request.UpdateItineraryItemRequest;
import __ps_5.group_planner.itinerary.service.ItineraryService;
import __ps_5.group_planner.response.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/trip/{tripId}/itinerary")
@Tag(name = "Itinerary Controller", description = "Endpoints for a trip's itinerary. Only members of the trip's group can use them")
public class ItineraryController {
    private final ItineraryService itineraryService;

    @GetMapping
    @Operation(summary = "Get a trip's itinerary", description = "Returns every activity of the trip, ordered by date and time. Add ?date=MM-dd-yyyy to get just one day")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200",
                    description = "Itinerary returned",
                    content = @Content(schema = @Schema(implementation = ItineraryItemDto.class, type = "array"))
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Not a member of the trip's group"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Trip not found")
    })
    public ResponseEntity<ApiResponse> getItinerary(
            @PathVariable Long tripId,
            @RequestParam(required = false) @DateTimeFormat(pattern = "MM-dd-yyyy") LocalDate date,
            @AuthenticationPrincipal AccountDetails currentUser) {
        try {
            List<ItineraryItemDto> items = itineraryService.getItinerary(tripId, currentUser.getId(), date);
            return ResponseEntity.ok(new ApiResponse("Itinerary found", items));
        } catch (EntityNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiResponse(e.getMessage(), null));
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiResponse(e.getMessage(), null));
        }
    }

    @GetMapping("/{itemId}")
    @Operation(summary = "Get one itinerary activity", description = "Returns a single activity of the trip by its ID")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200",
                    description = "Activity found",
                    content = @Content(schema = @Schema(implementation = ItineraryItemDto.class))
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Not a member of the trip's group"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Trip or activity not found")
    })
    public ResponseEntity<ApiResponse> getItineraryItem(
            @PathVariable Long tripId,
            @PathVariable Long itemId,
            @AuthenticationPrincipal AccountDetails currentUser) {
        try {
            ItineraryItemDto item = itineraryService.getItineraryItem(tripId, itemId, currentUser.getId());
            return ResponseEntity.ok(new ApiResponse("Itinerary activity found", item));
        } catch (EntityNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiResponse(e.getMessage(), null));
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiResponse(e.getMessage(), null));
        }
    }

    @PostMapping
    @Operation(summary = "Add an activity to the itinerary", description = "Adds an activity (title, date as MM-dd-yyyy, time as HH:mm, location, optional description) to the trip")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200",
                    description = "Activity added",
                    content = @Content(schema = @Schema(implementation = ItineraryItemDto.class))
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid request body"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Not a member of the trip's group"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Trip not found")
    })
    public ResponseEntity<ApiResponse> createItineraryItem(
            @PathVariable Long tripId,
            @Valid @RequestBody CreateItineraryItemRequest request,
            @AuthenticationPrincipal AccountDetails currentUser) {
        try {
            ItineraryItemDto item = itineraryService.createItineraryItem(tripId, currentUser.getId(), currentUser.getUsername(), request);
            return ResponseEntity.ok(new ApiResponse("Itinerary activity added", item));
        } catch (EntityNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiResponse(e.getMessage(), null));
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiResponse(e.getMessage(), null));
        }
    }

    @PutMapping("/{itemId}")
    @Operation(summary = "Edit an itinerary activity", description = "Updates only the fields that are sent in the body")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200",
                    description = "Activity updated",
                    content = @Content(schema = @Schema(implementation = ItineraryItemDto.class))
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid request body"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Not a member of the trip's group"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Trip or activity not found")
    })
    public ResponseEntity<ApiResponse> updateItineraryItem(
            @PathVariable Long tripId,
            @PathVariable Long itemId,
            @Valid @RequestBody UpdateItineraryItemRequest request,
            @AuthenticationPrincipal AccountDetails currentUser) {
        try {
            ItineraryItemDto item = itineraryService.updateItineraryItem(tripId, itemId, currentUser.getId(), request);
            return ResponseEntity.ok(new ApiResponse("Itinerary activity updated", item));
        } catch (EntityNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiResponse(e.getMessage(), null));
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiResponse(e.getMessage(), null));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new ApiResponse(e.getMessage(), null));
        }
    }

    @DeleteMapping("/{itemId}")
    @Operation(summary = "Delete an itinerary activity", description = "Removes an activity from the trip's itinerary")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Activity deleted"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Not a member of the trip's group"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Trip or activity not found")
    })
    public ResponseEntity<ApiResponse> deleteItineraryItem(
            @PathVariable Long tripId,
            @PathVariable Long itemId,
            @AuthenticationPrincipal AccountDetails currentUser) {
        try {
            itineraryService.deleteItineraryItem(tripId, itemId, currentUser.getId());
            return ResponseEntity.ok(new ApiResponse("Itinerary activity deleted", null));
        } catch (EntityNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiResponse(e.getMessage(), null));
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiResponse(e.getMessage(), null));
        }
    }
}