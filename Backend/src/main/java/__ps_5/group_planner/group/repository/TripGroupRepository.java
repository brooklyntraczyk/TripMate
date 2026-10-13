package __ps_5.group_planner.group.repository;

import __ps_5.group_planner.group.entity.TripGroup;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface TripGroupRepository extends JpaRepository<TripGroup, Long> {
    Optional<TripGroup> findByGroupName(String groupName);
}
