package __ps_5.group_planner.account.controller;

import __ps_5.group_planner.account.dto.AccountDto;
import __ps_5.group_planner.account.entity.Account;
import __ps_5.group_planner.account.security.accounts.AccountDetails;
import __ps_5.group_planner.account.service.AccountService;
import __ps_5.group_planner.response.ApiResponse;
import __ps_5.group_planner.trip.dto.TripDto;
import __ps_5.group_planner.trip.entity.Trip;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import __ps_5.group_planner.account.request.UpdateAccountRequest;
import jakarta.validation.Valid;

import java.util.List;

@RestController
@RequestMapping("/account")
@RequiredArgsConstructor
public class AccountController {
    private final AccountService accountService;

    @GetMapping
    public ResponseEntity<ApiResponse> getCurrentAccount(@AuthenticationPrincipal AccountDetails currentUser) {
        AccountDto acc = accountService.getAccountByUsername(currentUser.getUsername());
        return ResponseEntity.ok(new ApiResponse("Account found!", acc));
    }

    @GetMapping("/my-trips")
    public ResponseEntity<ApiResponse> getAllUserTrips(@AuthenticationPrincipal AccountDetails user) {
        List<TripDto> trips = accountService.getTripsForAccount(user.getId());
        return ResponseEntity.ok(new ApiResponse("All trips for user were found", trips));
    }

    @GetMapping("/{username}")
    public ResponseEntity<ApiResponse> getAccountByUsername(@PathVariable String username,
                                                            @AuthenticationPrincipal AccountDetails user) {
        if (!user.getUsername().equals(username)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(new ApiResponse("Access denied", null));
        }

        AccountDto acc = accountService.getAccountByUsername(username);
        return ResponseEntity.ok(new ApiResponse("Account found!", acc));
    }

    @GetMapping("/my-role")
    public ResponseEntity<ApiResponse> getAccountRole(@AuthenticationPrincipal AccountDetails user) {
        try {
            String role = accountService.getAccountRole(user.getId()).toString();
            return ResponseEntity.ok(new ApiResponse("Role for account " + user.getUsername() + " was found", role));
        } catch (EntityNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiResponse(e.getMessage(), null));
        }
    }

    @PutMapping
    public ResponseEntity<ApiResponse> updateAccount(
            @Valid @RequestBody UpdateAccountRequest request,
            @AuthenticationPrincipal AccountDetails currentUser) {

        Account updated = accountService.updateAccount(currentUser.getUsername(), request);
        return ResponseEntity.ok(new ApiResponse("Account updated successfully", updated));
    }

    @DeleteMapping("/{username}")
    public ResponseEntity<ApiResponse> deleteAccountByUsername(
            @PathVariable String username,
            @AuthenticationPrincipal AccountDetails currentUser) {

        if (!currentUser.getUsername().equals(username)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(new ApiResponse("Access denied", null));
        }

        accountService.deleteAccountByUsername(username);
        return ResponseEntity.ok(new ApiResponse("Account with username " + username + " was successfully deleted", null));
    }

    @DeleteMapping
    public ResponseEntity<ApiResponse> deleteCurrentAccount(@AuthenticationPrincipal AccountDetails currentUser) {
        accountService.deleteAccountByUsername(currentUser.getUsername());
        return ResponseEntity.ok(new ApiResponse("Your account was successfully deleted", null));
    }
}
