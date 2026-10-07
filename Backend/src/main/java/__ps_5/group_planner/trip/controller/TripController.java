package __ps_5.group_planner.trip.controller;

import __ps_5.group_planner.response.ApiResponse;
import __ps_5.group_planner.trip.dto.TripDto;
import __ps_5.group_planner.trip.request.CreateTripRequest;
import __ps_5.group_planner.trip.request.UpdateTripRequest;
import __ps_5.group_planner.trip.service.TripService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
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
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Trip found"),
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
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "All trips returned")
    })
    public ResponseEntity<ApiResponse> getAllTrips() {
        List<TripDto> dtos = tripService.getAllTrips();
        return ResponseEntity.ok(new ApiResponse("All trips successfully found!", dtos));
    }

    @PostMapping
    @Operation(summary = "Create trip", description = "Create a trip given the request body.")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Trip created")
    })
    public ResponseEntity<ApiResponse> createTrip(@RequestBody CreateTripRequest request) {
        Long id = tripService.createTrip(request);
        return ResponseEntity.ok(new ApiResponse("Create trip success!", id));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update a trip", description = "Update a trip given an ID and a request body.")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Trip updated"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Trip not found")
    })
    public ResponseEntity<ApiResponse> updateTrip(@PathVariable Long id, @RequestBody UpdateTripRequest request) {
        try {
            tripService.updateTrip(id, request);
            return ResponseEntity.ok(new ApiResponse("Update trip success!", null));
        } catch (EntityNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new ApiResponse(e.getMessage(), null));
        }
    }

    @PatchMapping("/{tripName}/{accountUsername}")
    @Operation(summary = "Add account to trip", description = "Add account to trip given a trip name and account name")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Account added to trip"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Trip/account not found"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Account is already in trip")
    })
    public ResponseEntity<ApiResponse> addAccountToTrip(@PathVariable String tripName, @PathVariable String accountUsername) {
        try {
            tripService.addAccountToTrip(tripName, accountUsername);
            return ResponseEntity.ok(new ApiResponse("Account with name " + accountUsername + " was successfully " +
                    "added to trip " + tripName, null));
        } catch (EntityNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiResponse(e.getMessage(), null));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new ApiResponse(e.getMessage(), null));
        }
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete trip by ID", description = "Deletes a trip given an ID.")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Trip deleted"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Trip not found")
    })
    public ResponseEntity<ApiResponse> deleteTripById(@PathVariable Long id) {
        try {
            tripService.deleteTripById(id);
            return ResponseEntity.ok(new ApiResponse("Trip with id " + id + " was successfully deleted", null));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new ApiResponse("Trip with id " + id + " was not found!", null));
        }
    }
}
