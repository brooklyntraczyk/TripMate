package __ps_5.group_planner.group.repository;

import __ps_5.group_planner.group.entity.TripGroup;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface TripGroupRepository extends JpaRepository<TripGroup, Long> {
    Optional<TripGroup> findByGroupName(String groupName);
    @Query("SELECT DISTINCT tg FROM TripGroup tg " +
            "LEFT JOIN tg.accounts a " +
            "LEFT JOIN a.account acc " +
            "WHERE acc.username = :username OR tg.owner.username = :username")
    List<TripGroup> findAllByUsername(@Param("username") String username);

    Optional<TripGroup> findByInviteCode(String inviteCode);
}
