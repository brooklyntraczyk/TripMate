package __ps_5.group_planner.many_to_many_entities;

import org.springframework.data.jpa.repository.JpaRepository;

public interface AccountTripRepository extends JpaRepository<AccountTrip, Long> {
    boolean existsByTripIdAndAccountId(Long id, Long id1);
}
