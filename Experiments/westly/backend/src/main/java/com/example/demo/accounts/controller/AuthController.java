package com.example.demo.accounts.controller;

import com.example.demo.accounts.dto.AccountDto;
import com.example.demo.accounts.entity.Account;
import com.example.demo.accounts.request.AccountLoginRequest;
import com.example.demo.accounts.request.CreateAccountRequest;
import com.example.demo.accounts.response.ApiResponse;
import com.example.demo.accounts.security.accounts.AccountDetails;
import com.example.demo.accounts.security.jwt.JwtAuthenticationResponse;
import com.example.demo.accounts.security.jwt.JwtUtils;
import com.example.demo.accounts.service.AccountService;
import com.example.demo.exceptions.AlreadyExistsException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import static org.springframework.http.HttpStatus.CONFLICT;

@RestController
@RequiredArgsConstructor
@RequestMapping("/auth")
public class AuthController {
    private final AuthenticationManager authenticationManager;
    private final AccountService accountService;
    private final JwtUtils jwtUtils;

    @PostMapping("/login")
    public ResponseEntity<JwtAuthenticationResponse> login(@RequestBody AccountLoginRequest request) {
        Authentication auth = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getUsername(),
                        request.getPassword()
                )
        );

        SecurityContextHolder.getContext().setAuthentication(auth);
        AccountDetails userDetails = (AccountDetails) auth.getPrincipal();
        String token = jwtUtils.generateToken(userDetails);
        return ResponseEntity.ok(new JwtAuthenticationResponse(token));
    }

    @PostMapping("/register")
    public ResponseEntity<ApiResponse> register(@RequestBody CreateAccountRequest request) {
        try {
            Account acc = accountService.createAccount(request);
            AccountDto dto = accountService.convertToDto(acc);
            return ResponseEntity.ok(new ApiResponse("Created account successfully!", dto));
        } catch (AlreadyExistsException e) {
            return ResponseEntity.status(CONFLICT).body(new ApiResponse(e.getMessage(), null));
        }
    }

}
