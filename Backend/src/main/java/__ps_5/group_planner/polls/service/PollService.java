package __ps_5.group_planner.polls.service;

import __ps_5.group_planner.account.entity.Account;
import __ps_5.group_planner.account.repository.AccountRepository;
import __ps_5.group_planner.polls.dto.PollDto;
import __ps_5.group_planner.polls.entity.Poll;
import __ps_5.group_planner.polls.mapper.PollMapper;
import __ps_5.group_planner.polls.repository.PollOptionRepository;
import __ps_5.group_planner.polls.repository.PollRepository;
import __ps_5.group_planner.polls.repository.PollVoteRepository;
import __ps_5.group_planner.polls.request.CreatePollRequest;
import __ps_5.group_planner.polls.request.UpdatePollRequest;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PollService {
    private final PollRepository pollRepository;
    private final PollOptionRepository pollOptionRepository;
    private final PollVoteRepository pollVoteRepository;
    private final AccountRepository accountRepository;
    private final PollMapper pollMapper;

    public PollDto getPollById(Long id) throws EntityNotFoundException {
        Poll poll = pollRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Poll with id " + id + " was not found"));
        return convertToDto(poll);
    }

    public List<PollDto> getAllPolls() {
        List<Poll> polls = pollRepository.findAll();
        return polls.stream().map(this::convertToDto).toList();
    }

    @Transactional
    public Long createPoll(Long creatorId, CreatePollRequest request) throws EntityNotFoundException {
        Account owner = accountRepository.findById(creatorId)
                .orElseThrow(() -> new EntityNotFoundException("Your account with id " + creatorId + " was not found"));

        Poll poll = pollMapper.toEntity(request);
        poll.setOwner(owner);
        pollRepository.save(poll);

        return poll.getId();
    }

    @Transactional
    public void updatePoll(Long pollId, UpdatePollRequest request) throws EntityNotFoundException {
        Poll poll = pollRepository.findById(pollId)
                .orElseThrow(() -> new EntityNotFoundException("Poll with id " + pollId + " was not found"));

        pollMapper.updateEntityFromRequest(request, poll);
        pollRepository.save(poll);
    }

    @Transactional
    public void deletePoll(Long pollId) throws EntityNotFoundException {
        Poll poll = pollRepository.findById(pollId)
                .orElseThrow(() -> new EntityNotFoundException("Poll with id " + pollId + " was not found"));

        pollRepository.delete(poll);
    }

    private PollDto convertToDto(Poll poll) {
        return pollMapper.toDto(poll);
    }
}
