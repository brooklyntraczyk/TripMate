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
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

// TODO: postman endpoint tests and more endpoint additions.
// TODO: Maybe try hooking this up to swagger

@RestController
@RequiredArgsConstructor
@RequestMapping("/account")
public class AccountController {
    private final AccountService accountService;

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse> getAccountById(@PathVariable Long id) {
        Account acc = accountService.getAccountById(id);

        if (acc == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new ApiResponse("Account with id " + id + " was not found.", null));
        }

        AccountDto dto = accountService.convertToDto(acc);
        return ResponseEntity.ok(new ApiResponse("Find Account success!", dto));
    }

    @GetMapping("/username/{username}")
    public ResponseEntity<ApiResponse> getAccountByUsername(@PathVariable String username) {
        Account acc = accountService.getAccountByUsername(username);

        if (acc == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new ApiResponse("Account with username " + username + " was not found.", null));
        }

        AccountDto dto = accountService.convertToDto(acc);
        return ResponseEntity.ok(new ApiResponse("Find Account success!", dto));
    }

    @GetMapping("/all")
    public ResponseEntity<ApiResponse> getAllAccounts() {
        List<Account> allAccounts = accountService.getAllAccounts();
        return ResponseEntity.ok(new ApiResponse("All accounts returned successfully", allAccounts));
    }

    @GetMapping("/all-pages")
    public ResponseEntity<ApiResponse> getAllAccounts(@RequestParam int page, @RequestParam int limit) {
        List<Account> allAccounts = accountService.getPaginatedAccounts(page, limit);
        return ResponseEntity.ok(new ApiResponse("All accounts returned successfully", allAccounts));
    }

    @PostMapping
    public ResponseEntity<ApiResponse> createAccount(@RequestBody CreateAccountRequest request) {
        accountService.createAccount(request);
        return ResponseEntity.ok(new ApiResponse("Account successfully created", null));
    }

    @PutMapping
    public ResponseEntity<ApiResponse> updateAccount(@RequestBody UpdateAccountRequest request) {
        try {
            accountService.findAccountByUsernameAndUpdateAccount(request);
            return ResponseEntity.ok(new ApiResponse("Account successfully updated", null));
        } catch (ItemNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiResponse(e.getMessage(), null));
        }
    }

    @PatchMapping("/update-role")
    public ResponseEntity<ApiResponse> updateRole(@RequestParam String username, @RequestParam Role role) {
        try {
            accountService.updateAccountRole(username, role);
            return ResponseEntity.ok(new ApiResponse("Account role successfully updated", null));
        } catch (ItemNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiResponse(e.getMessage(), null));
        }
    }

    @PatchMapping("/update-password")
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
    public ResponseEntity<ApiResponse> deactivateAccount(@PathVariable Long id) {
        Account acc = accountService.getAccountById(id);

        if (acc == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new ApiResponse("Account with id " + id + " was not found.", null));
        }

        acc.setActivated(false);
        return ResponseEntity.ok(new ApiResponse("Account was successfully deactivated", null));
    }

    @PatchMapping("/{id}/activate")
    public ResponseEntity<ApiResponse> activateAccount(@PathVariable Long id) {
        Account acc = accountService.getAccountById(id);

        if (acc == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new ApiResponse("Account with id " + id + " was not found.", null));
        }

        acc.setActivated(true);
        return ResponseEntity.ok(new ApiResponse("Account was successfully deactivated", null));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse> deleteAccount(@PathVariable Long id) {
        accountService.deleteAccountById(id);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).body(new ApiResponse("Account successfully deleted", null));
    }

    @DeleteMapping("/batch-delete")
    public ResponseEntity<ApiResponse> deleteBatchAccounts(@RequestBody List<Long> ids) {
        for (Long id : ids) {
            accountService.deleteAccountById(id);
        }
        return ResponseEntity.status(HttpStatus.NO_CONTENT).body(new ApiResponse("Account successfully deleted", null));
    }

}
