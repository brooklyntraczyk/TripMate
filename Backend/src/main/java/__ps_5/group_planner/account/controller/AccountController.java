package __ps_5.group_planner.account.controller;

import __ps_5.group_planner.account.service.AccountService;
import __ps_5.group_planner.response.ApiResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import __ps_5.group_planner.account.dto.AccountDto;
import __ps_5.group_planner.account.request.UpdateAccountRequest;
import __ps_5.group_planner.account.security.accounts.AccountDetails;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;

@Controller
@RequestMapping("/account")
@RequiredArgsConstructor
public class AccountController {
    private final AccountService accountService;

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse> deleteAccountById(@PathVariable Long id) {
        accountService.deleteAccount(id);
        return ResponseEntity
                .ok(new ApiResponse("Account with id " + id + " was successfully deleted", null));
    }
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse> updateAccount(@PathVariable Long id,
                                                     @Valid @RequestBody UpdateAccountRequest request,
                                                     @AuthenticationPrincipal AccountDetails principal) {
        if (!principal.getId().equals(id)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(new ApiResponse("You can only edit your own account", null));
        }
        AccountDto updated = accountService.updateAccount(id, request);
        return ResponseEntity.ok(new ApiResponse("Account updated successfully", updated));
    }
}
