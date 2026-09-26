package __ps_5.group_planner.trip.controller;

import __ps_5.group_planner.response.ApiResponse;
import __ps_5.group_planner.trip.request.CreateTripRequest;
import __ps_5.group_planner.trip.request.UpdateTripRequest;
import __ps_5.group_planner.trip.service.TripService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/trip")
public class TripController {
    private final TripService tripService;

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse> getTripById(@PathVariable Long id) {
        // TODO
    }

    @GetMapping("/all")
    public ResponseEntity<ApiResponse> getAllTrips() {
        // TODO
    }

    @PostMapping
    public ResponseEntity<ApiResponse> createTrip(CreateTripRequest request) {
        // TODO
    }

    @PutMapping
    public ResponseEntity<ApiResponse> updateTrip(UpdateTripRequest request) {
        // TODO
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse> deleteTripById(@PathVariable Long id) {
        // TODO
    }
}
