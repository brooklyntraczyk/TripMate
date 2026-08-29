package com.example.demo.accounts.service;

import com.example.demo.accounts.dto.AccountDto;
import com.example.demo.accounts.entity.Account;
import org.springframework.stereotype.Service;

@Service
public class AccountService {

    public AccountDto convertToDto(Account acc) {
        if (acc == null) return null;

        AccountDto dto = new AccountDto();
        dto.setId(acc.getId());
        dto.setUsername(acc.getUsername());
        return dto;
    }

}
