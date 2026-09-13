package com.example.demo1.accounts.controller;

import com.example.demo1.accounts.dto.AccountDto;
import com.example.demo1.accounts.entity.Account;
import com.example.demo1.accounts.enums.Role;
import com.example.demo1.accounts.request.CreateAccountRequest;
import com.example.demo1.accounts.request.UpdateAccountRequest;
import com.example.demo1.accounts.request.UpdatePasswordRequest;
import com.example.demo1.accounts.response.ApiResponse;
import com.example.demo1.accounts.service.AccountService;
import com.example.demo1.exceptions.ItemNotFoundException;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

// TODO: Don't forget to set headers

// Swagger URL: http://localhost:8081/swagger-ui/index.html

// TODO: update swagger

@RestController
@RequiredArgsConstructor
@RequestMapping("/account")
@Tag(name="Account Controller", description = "Endpoints for managing user accounts")
public class AccountController {
    private final AccountService accountService;

    @GetMapping("/{id}")
    @Operation(summary = "Get account by ID", description = "Retrieves the account by it's unique primary key.")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Account found"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Account not found")
    })
    public ResponseEntity<ApiResponse> getAccountById(
            @Parameter(description = "ID of the account to fetch") @PathVariable Long id) {
        Account acc = accountService.getAccountById(id);

        if (acc == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new ApiResponse("Account with id " + id + " was not found.", null));
        }

        AccountDto dto = accountService.convertToDto(acc);
        return ResponseEntity.ok(new ApiResponse("Find Account success!", dto));
    }

    @Operation(summary = "Get account by username", description = "Retrieves the account by it's username.")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Account found"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Account not found")
    })
    @GetMapping("/username/{username}")
    public ResponseEntity<ApiResponse> getAccountByUsername(
            @Parameter(description = "username of the account to fetch") @PathVariable String username) {
        Account acc = accountService.getAccountByUsername(username);

        if (acc == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new ApiResponse("Account with username " + username + " was not found.", null));
        }

        AccountDto dto = accountService.convertToDto(acc);
        return ResponseEntity.ok(new ApiResponse("Find Account success!", dto));
    }

    @Operation(summary = "Get all accounts", description = "Retrieves all unpaginated accounts.")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Accounts found"),
    })
    @GetMapping("/all")
    public ResponseEntity<ApiResponse> getAllAccounts() {
        List<Account> allAccounts = accountService.getAllAccounts();
        return ResponseEntity.ok(new ApiResponse("All accounts returned successfully", allAccounts));
    }

    @Operation(summary = "Get paginated accounts", description = "Retrieves all paginated accounts.")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Accounts found"),
    })
    @GetMapping("/all-pages")
    public ResponseEntity<ApiResponse> getAllAccounts(
            @Parameter(description = "Page number") @RequestParam int page,
            @Parameter(description = "Number of records per page") @RequestParam int limit) {
        List<Account> allAccounts = accountService.getPaginatedAccounts(page, limit);
        return ResponseEntity.ok(new ApiResponse("All accounts returned successfully", allAccounts));
    }

    @Operation(summary = "Create a new account", description = "Registers a new account in the system.")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Account successfully created"),
    })
    @PostMapping
    public ResponseEntity<ApiResponse> createAccount(@RequestBody CreateAccountRequest request) {
        accountService.createAccount(request);
        return ResponseEntity.ok(new ApiResponse("Account successfully created", null));
    }

    @PutMapping
    @Operation(summary = "Update an account", description = "Updates general account details in the system.")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Account successfully updated"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Account not found")
    })
    public ResponseEntity<ApiResponse> updateAccount(@RequestBody UpdateAccountRequest request) {
        try {
            accountService.findAccountByUsernameAndUpdateAccount(request);
            return ResponseEntity.ok(new ApiResponse("Account successfully updated", null));
        } catch (ItemNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiResponse(e.getMessage(), null));
        }
    }

    @PatchMapping("/update-role")
    @Operation(summary = "Update role", description = "Updates the account's role in the system.")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Role successfully updated"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Account not found")
    })
    public ResponseEntity<ApiResponse> updateRole(
            @Parameter(description = "Username of the account to update") @RequestParam String username,
            @Parameter(description = "New role to give the account") @RequestParam Role role) {
        try {
            accountService.updateAccountRole(username, role);
            return ResponseEntity.ok(new ApiResponse("Account role successfully updated", null));
        } catch (ItemNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiResponse(e.getMessage(), null));
        }
    }

    @PatchMapping("/update-password")
    @Operation(summary = "Update password", description = "Updates the account's password in the system.")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Password successfully updated"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Incorrect existing password"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Account not found")
    })
    public ResponseEntity<ApiResponse> updatePassword(@RequestBody UpdatePasswordRequest request) {
        try {
            boolean didUpdatePassword = accountService.updatePassword(request);

            if (!didUpdatePassword) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(new ApiResponse("Password entered is incorrect", null));
            }
        } catch (ItemNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new ApiResponse("Account with username " + request.getUsername() + " was not found", null));
        }

        return ResponseEntity.ok(new ApiResponse("Password updated successfully", null));
    }

    @PatchMapping("/{id}/deactivate")
    @Operation(summary = "Deactivate an account", description = "Deactivates the account in the system.")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Account successfully deactivated"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Account not found")
    })
    public ResponseEntity<ApiResponse> deactivateAccount(
            @Parameter(description = "ID of the account to deactivate") @PathVariable Long id) {
        Account acc = accountService.getAccountById(id);

        if (acc == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new ApiResponse("Account with id " + id + " was not found.", null));
        }

        acc.setActivated(false);
        return ResponseEntity.ok(new ApiResponse("Account was successfully deactivated", null));
    }

    @PatchMapping("/{id}/activate")
    @Operation(summary = "Activate an account", description = "Activates the account in the system.")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Account successfully activated"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Account not found")
    })
    public ResponseEntity<ApiResponse> activateAccount(
            @Parameter(description = "ID of the account to activate") @PathVariable Long id) {
        Account acc = accountService.getAccountById(id);

        if (acc == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new ApiResponse("Account with id " + id + " was not found.", null));
        }

        acc.setActivated(true);
        return ResponseEntity.ok(new ApiResponse("Account was successfully activated", null));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Deletes an account", description = "Deletes the account in the system given it's ID.")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "204", description = "Account successfully deleted")
    })
    public ResponseEntity<ApiResponse> deleteAccount(
            @Parameter(description = "ID of the account to delete") @PathVariable Long id) {
        accountService.deleteAccountById(id);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).body(new ApiResponse("Account successfully deleted", null));
    }

    @DeleteMapping("/batch-delete")
    @Operation(summary = "Batch delete accounts", description = "Deletes multiple accounts given a list of IDs.")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "204", description = "Accounts successfully deleted")
    })
    public ResponseEntity<ApiResponse> deleteBatchAccounts(@RequestBody List<Long> ids) {
        for (Long id : ids) {
            accountService.deleteAccountById(id);
        }
        return ResponseEntity.status(HttpStatus.NO_CONTENT).body(new ApiResponse("Account successfully deleted", null));
    }

}
