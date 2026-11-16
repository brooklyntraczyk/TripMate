package __ps_5.group_planner.polls.repository;

import __ps_5.group_planner.polls.entity.Poll;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PollRepository extends JpaRepository<Poll, Long> {
}
