package __ps_5.group_planner.polls.repository;

import __ps_5.group_planner.polls.entity.PollOption;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PollOptionRepository extends JpaRepository<Long, PollOption> {
}
