package __ps_5.group_planner.account.repository;

import __ps_5.group_planner.account.entity.Account;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AccountRepository extends JpaRepository<Account, Long> {
}
