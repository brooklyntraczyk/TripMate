package com.example.demo1.accounts.service;

import com.example.demo1.accounts.dto.AccountDto;
import com.example.demo1.accounts.entity.Account;
import com.example.demo1.accounts.enums.Role;
import com.example.demo1.accounts.repository.AccountRepository;
import com.example.demo1.accounts.request.CreateAccountRequest;
import com.example.demo1.accounts.request.UpdateAccountRequest;
import com.example.demo1.accounts.request.UpdatePasswordRequest;
import com.example.demo1.exceptions.ItemNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
@RequiredArgsConstructor
public class AccountService {
    private final AccountRepository accountRepository;

    public Account getAccountById(Long id) {
        return accountRepository.findById(id).orElseThrow(
                () -> new ItemNotFoundException("Account id: " + id + " was not found"));
    }

    public Account getAccountByUsername(String username) {
        return accountRepository.findByUsername(username).orElseThrow(
                () -> new ItemNotFoundException("Account username: " + username + " was not found"));
    }

    public List<Account> getAllAccounts() {
        return (List<Account>) accountRepository.findAll();
    }

    public List<Account> getPaginatedAccounts(int page, int limit) {
        List<Account> allAccounts = getAllAccounts();

        if (page < 0 || limit <= 0) {
            return Collections.emptyList();
        }

        int fromIndex = page * limit;
        if (fromIndex >= allAccounts.size()) {
            return Collections.emptyList();
        }

        int toIndex = Math.min(fromIndex + limit, allAccounts.size());
        return allAccounts.subList(fromIndex, toIndex);
    }

    public void createAccount(CreateAccountRequest request) {
        Account acc = new Account();
        acc.setUsername(request.getUsername());
        acc.setPassword(request.getPassword());
        acc.setEmail(request.getEmail());
        acc.setRole(request.getRole());
        accountRepository.save(acc);
    }

    public void findAccountByUsernameAndUpdateAccount(UpdateAccountRequest request) {
        Account accountToUpdate = getAccountByUsername(request.getUsername());

        if (accountToUpdate == null) {
            throw new ItemNotFoundException("Account " + request.getUsername() + " was not found");
        }

        accountToUpdate.setAge(request.getAge());
        accountToUpdate.setUsername(request.getUsername());
        accountToUpdate.setEmail(request.getEmail());
        accountToUpdate.setBioDescription(request.getBioDescription());
        accountToUpdate.setGender(request.getGender());
        accountToUpdate.setFavoriteActivities(request.getFavoriteActivities());
        accountRepository.save(accountToUpdate);
    }

    public void updateAccountRole(String username, Role role) {
        Account acc = getAccountByUsername(username);

        if (acc == null) {
            throw new ItemNotFoundException("Account " + username + " was not found");
        }

        acc.setRole(role);
        accountRepository.save(acc);
    }

    public boolean updatePassword(UpdatePasswordRequest request) {
        Account acc = getAccountByUsername(request.getUsername());
        if (acc.getPassword().equals(request.getOldPassword())) {
            acc.setPassword(request.getNewPassword());
            return true;
        } else {
            return false;
        }
    }

    public void deleteAccountById(Long id) {
        accountRepository.findById(id)
                .ifPresent(accountRepository::delete);
    }

    public AccountDto convertToDto(Account acc) {
        if (acc == null) return null;

        AccountDto dto = new AccountDto();
        dto.setId(acc.getId());
        dto.setUsername(acc.getUsername());
        return dto;
    }
}
