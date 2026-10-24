package __ps_5.group_planner.many_to_many_entities;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface AccountTripGroupRepository extends JpaRepository<AccountTripGroup, Long> {
    boolean existsByTripGroupIdAndAccountId(Long id, Long id1);

    Optional<AccountTripGroup> findByTripGroupIdAndAccountId(Long id, Long id1);
}
