package __ps_5.group_planner.account.controller;

import __ps_5.group_planner.account.dto.PreferencesDto;
import __ps_5.group_planner.account.request.PreferencesRequest;
import __ps_5.group_planner.account.service.PreferencesService;
import __ps_5.group_planner.response.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/preferences")
@RequiredArgsConstructor
@Tag(name = "Preferences Controller", description = "Endpoints for account preferences")
public class PreferencesController {
    private final PreferencesService preferencesService;

    @PostMapping("/{username}")
    @Operation(summary = "Create preferences", description = "Creates preferences for the given username.")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Preferences saved"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Account not found"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "The request body sent is invalid")
    })
    public ResponseEntity<ApiResponse> createPreferences(@PathVariable String username,
                                                         @RequestBody PreferencesRequest request) {
        PreferencesDto saved = preferencesService.savePreferences(username, request);
        return ResponseEntity.ok(new ApiResponse("Preferences saved successfully", saved));
    }

    @GetMapping("/{username}")
    @Operation(summary = "Get preferences", description = "Gets the preferences for the given username.")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Preferences retrieved"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Preferences not set for this account")
    })
    public ResponseEntity<ApiResponse> getPreferences(@PathVariable String username) {
        PreferencesDto prefs = preferencesService.getPreferences(username);
        return ResponseEntity.ok(new ApiResponse("Preferences retrieved successfully", prefs));
    }

    @GetMapping
    @Operation(summary = "List preferences", description = "Gets the preferences for every account.")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Preferences list retrieved")
    })
    public ResponseEntity<ApiResponse> listPreferences() {
        return ResponseEntity.ok(new ApiResponse("Preferences list retrieved successfully",
                preferencesService.listAllPreferences()));
    }

    @PutMapping("/{username}")
    @Operation(summary = "Update preferences", description = "Updates the preferences for the given username.")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Preferences updated"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Account not found"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "The request body sent is invalid")
    })
    public ResponseEntity<ApiResponse> updatePreferences(@PathVariable String username,
                                                         @RequestBody PreferencesRequest request) {
        PreferencesDto updated = preferencesService.savePreferences(username, request);
        return ResponseEntity.ok(new ApiResponse("Preferences updated successfully", updated));
    }

    @DeleteMapping("/{username}")
    @Operation(summary = "Delete preferences", description = "Deletes the preferences for the given username.")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Preferences deleted"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Preferences not set for this account")
    })
    public ResponseEntity<ApiResponse> deletePreferences(@PathVariable String username) {
        preferencesService.deletePreferences(username);
        return ResponseEntity.ok(new ApiResponse("Preferences deleted successfully", null));
    }
}