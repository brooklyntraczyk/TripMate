package __ps_5.group_planner.trip.controller;

import __ps_5.group_planner.response.ApiResponse;
import __ps_5.group_planner.trip.dto.TripDto;
import __ps_5.group_planner.trip.request.CreateTripRequest;
import __ps_5.group_planner.trip.request.UpdateTripRequest;
import __ps_5.group_planner.trip.service.TripService;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/trip")
public class TripController {
    private final TripService tripService;

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse> getTripById(@PathVariable Long id) {
        try {
            TripDto dto = tripService.getTripById(id);
            return ResponseEntity.ok(new ApiResponse("Tip was found!", dto));
        } catch (EntityNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new ApiResponse("Trip with id " + id + " was not found.", null));
        }
    }

    @GetMapping("/all")
    public ResponseEntity<ApiResponse> getAllTrips() {
        List<TripDto> dtos = tripService.getAllTrips();
        return ResponseEntity.ok(new ApiResponse("All trips successfully found!", dtos));
    }

    @PostMapping
    public ResponseEntity<ApiResponse> createTrip(CreateTripRequest request) {
        tripService.createTrip(request);
        return ResponseEntity.ok(new ApiResponse("Create trip success!", null));
    }

    @PutMapping
    public ResponseEntity<ApiResponse> updateTrip(Long id, UpdateTripRequest request) {
        try {
            tripService.updateTrip(id, request);
            return ResponseEntity.ok(new ApiResponse("Update trip success!", null));
        } catch (EntityNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new ApiResponse("Trip with id " + id + " was not found!", null));
        }
    }

    @DeleteMapping("/{id}")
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
