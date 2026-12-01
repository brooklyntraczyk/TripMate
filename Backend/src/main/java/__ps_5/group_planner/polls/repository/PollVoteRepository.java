package __ps_5.group_planner.polls.repository;

import __ps_5.group_planner.polls.entity.PollVote;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PollVoteRepository extends JpaRepository<PollVote, Long> {
    Optional<PollVote> findByVoterIdAndPollOption_Poll_Id(Long voterId, Long pollId);
}
