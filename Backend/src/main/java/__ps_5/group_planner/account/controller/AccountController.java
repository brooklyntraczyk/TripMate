package __ps_5.group_planner.account.controller;

import __ps_5.group_planner.account.dto.AccountDto;
import __ps_5.group_planner.account.entity.Account;
import __ps_5.group_planner.account.security.accounts.AccountDetails;
import __ps_5.group_planner.account.service.AccountService;
import __ps_5.group_planner.response.ApiResponse;
import __ps_5.group_planner.trip.dto.TripDto;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import __ps_5.group_planner.account.request.UpdateAccountRequest;
import jakarta.validation.Valid;

import java.util.List;

@RestController
@RequestMapping("/account")
@RequiredArgsConstructor
@Tag(name = "Account Controller", description = "Endpoints for managing accounts")
public class AccountController {
    private final AccountService accountService;

    @GetMapping
    @Operation(summary = "Get account", description = "Retrieves the user's account based on jwt token")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200",
                    description = "Account found",
                    content = @Content(schema = @Schema(implementation = AccountDto.class))),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Account not found")
    })
    public ResponseEntity<ApiResponse> getCurrentAccount(@AuthenticationPrincipal AccountDetails currentUser) {
        try {
            AccountDto acc = accountService.getAccountByUsername(currentUser.getUsername());
            return ResponseEntity.ok(new ApiResponse("Account found!", acc));
        } catch (EntityNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiResponse(e.getMessage(), null));
        }
    }

    @GetMapping("/my-trips")
    @Operation(summary = "Get trips account is in", description = "Retrieves the user's trips they are in")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200",
                    description = "Account found",
                    content = @Content(schema = @Schema(implementation = TripDto.class, type = "array"))),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Account not found")
    })
    public ResponseEntity<ApiResponse> getAllUserTrips(@AuthenticationPrincipal AccountDetails user) {
        try {
            List<TripDto> trips = accountService.getTripsForAccount(user.getId());
            return ResponseEntity.ok(new ApiResponse("All trips for user were found", trips));
        } catch (EntityNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiResponse(e.getMessage(), null));
        }
    }

    @GetMapping("/{username}")
    @Operation(summary = "Get my account by username", description = "Retrieves the user's account based on username")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200",
                    description = "Account found",
                    content = @Content(schema = @Schema(implementation = AccountDto.class))),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Account not found"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Account is not yours to see")
    })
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
    @Operation(summary = "Get my account role", description = "Retrieves the user's role")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200",
                    description = "Account role found",
                    content = @Content(schema = @Schema(type = "string", example = "ROLE_USER")))
    })
    public ResponseEntity<ApiResponse> getAccountRole(@AuthenticationPrincipal AccountDetails user) {
        try {
            String role = accountService.getAccountRole(user.getId()).toString();
            return ResponseEntity.ok(new ApiResponse("Role for account " + user.getUsername() + " was found", role));
        } catch (EntityNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiResponse(e.getMessage(), null));
        }
    }

    @PutMapping
    @Operation(summary = "Update my account", description = "Updates the user's account information")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200",
                    description = "Account updated successfully",
                    content = @Content(schema = @Schema(implementation = AccountDto.class))),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Account not found")
    })
    public ResponseEntity<ApiResponse> updateAccount(
            @Valid @RequestBody UpdateAccountRequest request,
            @AuthenticationPrincipal AccountDetails currentUser) {
        try {
            Account updated = accountService.updateAccount(currentUser.getUsername(), request);
            return ResponseEntity.ok(new ApiResponse("Account updated successfully", updated));
        } catch (EntityNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiResponse(e.getMessage(), null));
        }
    }

    @DeleteMapping("/{username}")
    @Operation(summary = "Delete user account", description = "Deletes a user's account")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Account deletion success"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "You don't have access to delete this account")
    })
    @PreAuthorize("hasRole('ADMIN')")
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
    @Operation(summary = "Delete my account", description = "Deletes a user's account")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Account deletion success"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "You don't have access to delete this account")
    })
    public ResponseEntity<ApiResponse> deleteCurrentAccount(@AuthenticationPrincipal AccountDetails currentUser) {
        try {
            accountService.deleteAccountByUsername(currentUser.getUsername());
            return ResponseEntity.ok(new ApiResponse("Your account was successfully deleted", null));
        } catch (EntityNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiResponse(e.getMessage(), null));
        }
    }
}
