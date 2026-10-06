package __ps_5.group_planner.account.repository;

import __ps_5.group_planner.account.entity.Preferences;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PreferencesRepository extends JpaRepository<Preferences, Long> {
    Optional<Preferences> findByAccountId(Long accountId);

    Optional<Preferences> findByAccountUsername(String username);
}