package __ps_5.group_planner.polls.service;

import __ps_5.group_planner.account.entity.Account;
import __ps_5.group_planner.account.repository.AccountRepository;
import __ps_5.group_planner.group.entity.TripGroup;
import __ps_5.group_planner.group.repository.TripGroupRepository;
import __ps_5.group_planner.polls.dto.PollDto;
import __ps_5.group_planner.polls.dto.PollVoteDto;
import __ps_5.group_planner.polls.entity.Poll;
import __ps_5.group_planner.polls.entity.PollOption;
import __ps_5.group_planner.polls.entity.PollVote;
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
    private final TripGroupRepository tripGroupRepository;
    private final PollMapper pollMapper;

    @Transactional
    public PollDto getPollById(Long id) throws EntityNotFoundException {
        Poll poll = pollRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Poll with id " + id + " was not found"));
        return convertToDto(poll);
    }

    @Transactional
    public List<PollDto> getAllPolls() {
        List<Poll> polls = pollRepository.findAll();
        return polls.stream().map(this::convertToDto).toList();
    }

    @Transactional
    public List<PollDto> getPollsByGroupId(Long groupId) throws EntityNotFoundException {
        if (!tripGroupRepository.existsById(groupId)) {
            throw new EntityNotFoundException("Trip group with id " + groupId + " was not found");
        }
        List<Poll> polls = pollRepository.findByTripGroup_Id(groupId);
        return polls.stream().map(this::convertToDto).toList();
    }

    @Transactional
    public Long createPoll(Long creatorId, Long groupId, CreatePollRequest request) throws EntityNotFoundException {
        Account owner = accountRepository.findById(creatorId)
                .orElseThrow(() -> new EntityNotFoundException("Your account with id " + creatorId + " was not found"));

        TripGroup tripGroup = tripGroupRepository.findById(groupId)
                .orElseThrow(() -> new EntityNotFoundException("Trip group with id " + groupId + " was not found"));

        Poll poll = pollMapper.toEntity(request);
        poll.setOwner(owner);
        poll.setTripGroup(tripGroup);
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

    @Transactional
    public Long createPollOption(Long pollId, String optionText) throws EntityNotFoundException {
        Poll poll = pollRepository.findById(pollId)
                .orElseThrow(() -> new EntityNotFoundException("Poll with id " + pollId + " was not found"));

        PollOption option = new PollOption();
        option.setOptionText(optionText);
        option.setPoll(poll);

        pollOptionRepository.save(option);
        return option.getId();
    }

    @Transactional
    public List<PollOption> getPollOptions(Long pollId) throws EntityNotFoundException {
        Poll poll = pollRepository.findById(pollId)
                .orElseThrow(() -> new EntityNotFoundException("Poll with id " + pollId + " was not found"));
        return new java.util.ArrayList<>(poll.getOptions());
    }

    @Transactional
    public void updatePollOption(Long optionId, String newOptionText) throws EntityNotFoundException {
        PollOption option = pollOptionRepository.findById(optionId)
                .orElseThrow(() -> new EntityNotFoundException("Poll option with id " + optionId + " was not found"));

        option.setOptionText(newOptionText);
        pollOptionRepository.save(option);
    }

    @Transactional
    public void deletePollOption(Long optionId) throws EntityNotFoundException {
        PollOption option = pollOptionRepository.findById(optionId)
                .orElseThrow(() -> new EntityNotFoundException("Poll option with id " + optionId + " was not found"));

        pollOptionRepository.delete(option);
    }

    @Transactional
    public void castVote(Long userId, Long optionId) throws EntityNotFoundException {
        Account voter = accountRepository.findById(userId)
                .orElseThrow(() -> new EntityNotFoundException("Account with id " + userId + " was not found"));

        PollOption selectedOption = pollOptionRepository.findById(optionId)
                .orElseThrow(() -> new EntityNotFoundException("Poll option with id " + optionId + " was not found"));

        Long pollId = selectedOption.getPoll().getId();

        pollVoteRepository.findByVoterIdAndPollOption_Poll_Id(userId, pollId)
                .ifPresentOrElse(
                        (PollVote existingVote) -> {
                            existingVote.setPollOption(selectedOption);
                            pollVoteRepository.save(existingVote);
                        },
                        () -> {
                            PollVote newVote = new PollVote();
                            newVote.setVoter(voter);
                            newVote.setPollOption(selectedOption);
                            pollVoteRepository.save(newVote);
                        }
                );
    }

    @Transactional
    public void removeVote(Long userId, Long pollId) throws EntityNotFoundException {
        PollVote vote = pollVoteRepository.findByVoterIdAndPollOption_Poll_Id(userId, pollId)
                .orElseThrow(() -> new EntityNotFoundException("No vote found for user " + userId + " on poll " + pollId));

        pollVoteRepository.delete(vote);
    }

    @Transactional
    public List<PollVoteDto> getVotesForOption(Long optionId) throws EntityNotFoundException {
        PollOption option = pollOptionRepository.findById(optionId)
                .orElseThrow(() -> new EntityNotFoundException("Poll option with id " + optionId + " was not found"));

        return option.getVotes().stream().map(vote -> {
            PollVoteDto dto = new PollVoteDto();
            dto.setId(vote.getId());
            if (vote.getVoter() != null) {
                dto.setVoterId(vote.getVoter().getId());
                dto.setVoterUsername(vote.getVoter().getUsername());
            }
            return dto;
        }).toList();
    }

    private PollDto convertToDto(Poll poll) {
        return pollMapper.toDto(poll);
    }
}