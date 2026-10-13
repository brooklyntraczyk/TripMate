package __ps_5.group_planner.many_to_many_entities;

import org.springframework.data.jpa.repository.JpaRepository;

public interface AccountTripGroupRepository extends JpaRepository<AccountTripGroup, Long> {
    boolean existsByTripGroupIdAndAccountId(Long id, Long id1);
}
