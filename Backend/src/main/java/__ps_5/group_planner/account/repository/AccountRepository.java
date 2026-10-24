package __ps_5.group_planner.account.repository;

import __ps_5.group_planner.account.entity.Account;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface AccountRepository extends JpaRepository<Account, Long> {
    Optional<Account> findByUsername(String username);

    Optional<Account> getByUsername(String username);

    void deleteByUsername(String username);

    Account findByEmail(String email);
}
