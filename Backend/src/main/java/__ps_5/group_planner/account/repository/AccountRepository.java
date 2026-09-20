package __ps_5.group_planner.account.repository;

import __ps_5.group_planner.account.entity.Account;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.security.core.userdetails.UserDetails;

public interface AccountRepository extends JpaRepository<Account, Long> {
    UserDetails findByUsername(String username);
}
