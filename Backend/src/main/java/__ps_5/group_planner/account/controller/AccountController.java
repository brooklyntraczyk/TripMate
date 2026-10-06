package __ps_5.group_planner.account.controller;

import __ps_5.group_planner.account.entity.Account;
import __ps_5.group_planner.account.service.AccountService;
import __ps_5.group_planner.response.ApiResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import __ps_5.group_planner.account.request.UpdateAccountRequest;
import jakarta.validation.Valid;

// TODO: setup swagger once finalized

@RestController
@RequestMapping("/account")
@RequiredArgsConstructor
public class AccountController {
    private final AccountService accountService;

    @GetMapping("/{username}")
    public ResponseEntity<ApiResponse> getAccountByUsername(@PathVariable String username) {
        Account acc = accountService.getAccountByUsername(username);
        return ResponseEntity.ok(new ApiResponse("Account found!", acc));
    }

    @DeleteMapping("/{username}")
    public ResponseEntity<ApiResponse> deleteAccountByUsername(@PathVariable String username) {
        accountService.deleteAccountByUsername(username);
        return ResponseEntity
                .ok(new ApiResponse("Account with username " + username + " was successfully deleted", null));
    }

    @PutMapping
    public ResponseEntity<ApiResponse> updateAccount(@Valid @RequestBody UpdateAccountRequest request) {
        Account updated = accountService.updateAccount(request.getEmail(), request);
        return ResponseEntity.ok(new ApiResponse("Account updated successfully", updated));
    }
}
