package com.example.demo.accounts.controller;

import com.example.demo.accounts.dto.AccountDto;
import com.example.demo.accounts.entity.Account;
import com.example.demo.accounts.response.ApiResponse;
import com.example.demo.accounts.service.AccountService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;

@RestController
@RequiredArgsConstructor
public class AccountController {
    HashMap<Long, Account> accounts = new HashMap<>();

    private final AccountService accountService;

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse> getAccountById(@PathVariable Long id) {
        Account acc = accounts.getOrDefault(id, null);

        if (acc == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new ApiResponse("Account with id " + id + " was not found.", null));
        }

        AccountDto dto = accountService.convertToDto(acc);
        return ResponseEntity.ok(new ApiResponse("Find Account success!", dto));
    }

}
