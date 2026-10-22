package __ps_5.group_planner.map_pins.controller;

import __ps_5.group_planner.response.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/map-pin")
@Tag(name = "Map Pin Controller", description = "Endpoints for managing map pins")
public class MapPinController {

    @GetMapping("/all")
    public ResponseEntity<ApiResponse> getAllMapPins() {
        return null;
    }

    @PostMapping
    public ResponseEntity<ApiResponse> createMapPin() {
        return null;
    }

    @PutMapping
    public ResponseEntity<ApiResponse> updateMapPin() {
        return null;
    }

    @DeleteMapping
    public ResponseEntity<ApiResponse> deleteMapPin() {
        return null;
    }
}
