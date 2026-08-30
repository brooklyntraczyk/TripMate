package com.example.demo.accounts.service;

import com.example.demo.accounts.dto.AccountDto;
import com.example.demo.accounts.entity.Account;
import com.example.demo.accounts.request.CreateAccountRequest;
import com.example.demo.accounts.security.accounts.AccountDetails;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.HashMap;

@Service
@RequiredArgsConstructor
public class AccountService implements UserDetailsService {
    private final PasswordEncoder passwordEncoder;
    HashMap<Long, Account> accounts = new HashMap<>();

    public AccountDto convertToDto(Account acc) {
        if (acc == null) return null;

        AccountDto dto = new AccountDto();
        dto.setId(acc.getId());
        dto.setUsername(acc.getUsername());
        return dto;
    }

    public Account createAccount(CreateAccountRequest request) {
        Account acc = new Account();
        acc.setUsername(request.getUsername());
        acc.setPassword(passwordEncoder.encode(request.getPassword()));
        accounts.put(acc.getId(), acc);
        return acc;
    }

    public Account getAccountById(Long id) {
        return accounts.getOrDefault(id, null);
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        for (Account acc : accounts.values()) {
            if (acc.getUsername().equals(username)) {
                return AccountDetails.build(acc);
            }
        }
        return null;
    }

}
