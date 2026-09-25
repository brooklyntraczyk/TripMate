package __ps_5.group_planner.account.controller;

import __ps_5.group_planner.account.request.CreateAccountRequest;
import __ps_5.group_planner.account.service.AccountService;
import __ps_5.group_planner.response.ApiResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/account")
@RequiredArgsConstructor
public class AccountController {
    private final AccountService accountService;

    @DeleteMapping
    public ResponseEntity<ApiResponse> deleteAccountById(Long accountId) {
        accountService.deleteAccount(accountId);
        return ResponseEntity
                .ok(new ApiResponse("Account with id " + accountId + " was successfully deleted", null));
    }
}
