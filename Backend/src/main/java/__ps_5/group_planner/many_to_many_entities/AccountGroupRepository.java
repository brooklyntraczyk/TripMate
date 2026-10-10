package __ps_5.group_planner.many_to_many_entities;

import org.springframework.data.jpa.repository.JpaRepository;

public interface AccountGroupRepository extends JpaRepository<AccountGroup, Long> {
    boolean existsByGroupIdAndAccountId(Long id, Long id1);
}
