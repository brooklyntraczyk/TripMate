package __ps_5.group_planner.account.controller;

import __ps_5.group_planner.account.dto.PreferencesDto;
import __ps_5.group_planner.account.request.PreferencesRequest;
import __ps_5.group_planner.account.security.accounts.AccountDetails;
import __ps_5.group_planner.account.service.PreferencesService;
import __ps_5.group_planner.response.ApiResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/preferences")
@RequiredArgsConstructor
public class PreferencesController {
    private final PreferencesService preferencesService;

    @PostMapping("/{accountId}")
    public ResponseEntity<ApiResponse> createPreferences(@PathVariable Long accountId,
                                                         @Valid @RequestBody PreferencesRequest request,
                                                         @AuthenticationPrincipal AccountDetails principal) {
        if (!principal.getId().equals(accountId)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(new ApiResponse("You can only set your own preferences", null));
        }
        PreferencesDto saved = preferencesService.savePreferences(accountId, request);
        return ResponseEntity.ok(new ApiResponse("Preferences saved successfully", saved));
    }

    @GetMapping("/{accountId}")
    public ResponseEntity<ApiResponse> getPreferences(@PathVariable Long accountId,
                                                      @AuthenticationPrincipal AccountDetails principal) {
        if (!principal.getId().equals(accountId)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(new ApiResponse("You can only view your own preferences", null));
        }
        PreferencesDto prefs = preferencesService.getPreferences(accountId);
        return ResponseEntity.ok(new ApiResponse("Preferences retrieved successfully", prefs));
    }

    @PutMapping("/{accountId}")
    public ResponseEntity<ApiResponse> updatePreferences(@PathVariable Long accountId,
                                                         @Valid @RequestBody PreferencesRequest request,
                                                         @AuthenticationPrincipal AccountDetails principal) {
        if (!principal.getId().equals(accountId)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(new ApiResponse("You can only update your own preferences", null));
        }
        PreferencesDto updated = preferencesService.savePreferences(accountId, request);
        return ResponseEntity.ok(new ApiResponse("Preferences updated successfully", updated));
    }

    @DeleteMapping("/{accountId}")
    public ResponseEntity<ApiResponse> deletePreferences(@PathVariable Long accountId,
                                                         @AuthenticationPrincipal AccountDetails principal) {
        if (!principal.getId().equals(accountId)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(new ApiResponse("You can only delete your own preferences", null));
        }
        preferencesService.deletePreferences(accountId);
        return ResponseEntity.ok(new ApiResponse("Preferences deleted successfully", null));
    }
}