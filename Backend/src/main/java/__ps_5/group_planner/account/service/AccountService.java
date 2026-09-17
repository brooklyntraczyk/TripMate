package __ps_5.group_planner.account.service;

import __ps_5.group_planner.account.entity.Account;
import __ps_5.group_planner.account.repository.AccountRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AccountService {
    private final AccountRepository accountRepository;

    public void createAccount(String username) {
        Account acc = new Account();
        acc.setUsername(username);
        accountRepository.save(acc);
    }
}
