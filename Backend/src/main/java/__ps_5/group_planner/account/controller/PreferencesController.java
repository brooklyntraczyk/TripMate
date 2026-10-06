package __ps_5.group_planner.account.controller;

import __ps_5.group_planner.account.dto.PreferencesDto;
import __ps_5.group_planner.account.request.PreferencesRequest;
import __ps_5.group_planner.account.service.PreferencesService;
import __ps_5.group_planner.response.ApiResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/preferences")
@RequiredArgsConstructor
public class PreferencesController {
    private final PreferencesService preferencesService;

    @PostMapping("/{username}")
    public ResponseEntity<ApiResponse> createPreferences(@PathVariable String username,
                                                         @RequestBody PreferencesRequest request) {
        PreferencesDto saved = preferencesService.savePreferences(username, request);
        return ResponseEntity.ok(new ApiResponse("Preferences saved successfully", saved));
    }

    @GetMapping("/{username}")
    public ResponseEntity<ApiResponse> getPreferences(@PathVariable String username) {
        PreferencesDto prefs = preferencesService.getPreferences(username);
        return ResponseEntity.ok(new ApiResponse("Preferences retrieved successfully", prefs));
    }

    @GetMapping
    public ResponseEntity<ApiResponse> listPreferences() {
        return ResponseEntity.ok(new ApiResponse("Preferences list retrieved successfully",
                preferencesService.listAllPreferences()));
    }

    @PutMapping("/{username}")
    public ResponseEntity<ApiResponse> updatePreferences(@PathVariable String username,
                                                         @RequestBody PreferencesRequest request) {
        PreferencesDto updated = preferencesService.savePreferences(username, request);
        return ResponseEntity.ok(new ApiResponse("Preferences updated successfully", updated));
    }

    @DeleteMapping("/{username}")
    public ResponseEntity<ApiResponse> deletePreferences(@PathVariable String username) {
        preferencesService.deletePreferences(username);
        return ResponseEntity.ok(new ApiResponse("Preferences deleted successfully", null));
    }
}