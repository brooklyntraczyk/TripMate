package com.example.demo1.accounts.service;

import com.example.demo1.accounts.dto.AccountDto;
import com.example.demo1.accounts.entity.Account;
import com.example.demo1.accounts.enums.Role;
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
    private HashMap<Long, Account> accounts = new HashMap<>();
    private Long nextId = 1L;

    public Account getAccountById(Long id) {
        return accounts.getOrDefault(id, null);
    }

    public Account getAccountByUsername(String username) {
        return findAccountByUsername(username);
    }

    public List<Account> getAllAccounts() {
        return new ArrayList<>(accounts.values());
    }

    public List<Account> getPaginatedAccounts(int page, int limit) {
        List<Account> allAccounts = new ArrayList<>(accounts.values());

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
        acc.setId(nextId++);
        acc.setUsername(request.getUsername());
        acc.setPassword(request.getPassword());
        acc.setEmail(request.getEmail());
        acc.setRole(request.getRole());
        accounts.put(acc.getId(), acc);
    }

    public void findAccountByUsernameAndUpdateAccount(UpdateAccountRequest request) {
        Account accountToUpdate = findAccountByUsername(request.getUsername());

        if (accountToUpdate == null) {
            throw new ItemNotFoundException("Account " + request.getUsername() + " was not found");
        }

        accountToUpdate.setAge(request.getAge());
        accountToUpdate.setUsername(request.getUsername());
        accountToUpdate.setPassword(request.getPassword());
        accountToUpdate.setEmail(request.getEmail());
        accountToUpdate.setBioDescription(request.getBioDescription());
        accountToUpdate.setGender(request.getGender());
        accountToUpdate.setFavoriteActivities(request.getFavoriteActivities());
    }

    public void updateAccountRole(String username, Role role) {
        Account acc = findAccountByUsername(username);

        if (acc == null) {
            throw new ItemNotFoundException("Account " + username + " was not found");
        }

        acc.setRole(role);
    }

    public boolean updatePassword(UpdatePasswordRequest request) {
        Account acc = findAccountByUsername(request.getUsername());
        if (acc.getPassword().equals(request.getOldPassword())) {
            acc.setPassword(request.getNewPassword());
            return true;
        } else {
            return false;
        }
    }

    public void deleteAccountById(Long id) {
        accounts.remove(id);
    }

    public AccountDto convertToDto(Account acc) {
        if (acc == null) return null;

        AccountDto dto = new AccountDto();
        dto.setId(acc.getId());
        dto.setUsername(acc.getUsername());
        return dto;
    }

    private Account findAccountByUsername(String username) {
        for (Account acc : accounts.values()) {
            if (acc.getUsername().equals(username)) {
                return acc;
            }
        }
        return null;
    }

}
