package __ps_5.group_planner.trip.service.poll;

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
import __ps_5.group_planner.polls.service.PollService;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PollServiceTest {

    @Mock
    private PollRepository pollRepository;

    @Mock
    private PollOptionRepository pollOptionRepository;

    @Mock
    private PollVoteRepository pollVoteRepository;

    @Mock
    private AccountRepository accountRepository;

    @Mock
    private TripGroupRepository tripGroupRepository;

    @Mock
    private PollMapper pollMapper;

    @InjectMocks
    private PollService pollService;

    private Account mockAccount;
    private TripGroup mockTripGroup;
    private Poll mockPoll;
    private PollDto mockPollDto;
    private PollOption mockPollOption;

    @BeforeEach
    void setUp() {
        mockAccount = new Account();
        mockAccount.setId(1L);
        mockAccount.setUsername("testUser");

        mockTripGroup = new TripGroup();
        mockTripGroup.setId(5L);

        mockPoll = new Poll();
        mockPoll.setId(10L);
        mockPoll.setOwner(mockAccount);
        mockPoll.setTripGroup(mockTripGroup);

        mockPollDto = new PollDto();
        mockPollDto.setId(10L);

        mockPollOption = new PollOption();
        mockPollOption.setId(20L);
        mockPollOption.setOptionText("Option A");
        mockPollOption.setPoll(mockPoll);
    }

    @Test
    void whenGetPollById_thenReturnDto() {
        when(pollRepository.findById(10L)).thenReturn(Optional.of(mockPoll));
        when(pollMapper.toDto(mockPoll)).thenReturn(mockPollDto);

        PollDto result = pollService.getPollById(10L);

        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(10L);
        verify(pollRepository, times(1)).findById(10L);
    }

    @Test
    void whenGetPollByIdNotFound_thenThrowException() {
        when(pollRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> pollService.getPollById(99L))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessageContaining("Poll with id 99 was not found");
    }

    @Test
    void whenGetAllPolls_thenReturnList() {
        when(pollRepository.findAll()).thenReturn(List.of(mockPoll));
        when(pollMapper.toDto(mockPoll)).thenReturn(mockPollDto);

        List<PollDto> results = pollService.getAllPolls();

        assertThat(results).hasSize(1);
        verify(pollRepository, times(1)).findAll();
    }

    @Test
    void whenCreatePoll_thenReturnPollId() {
        CreatePollRequest request = new CreatePollRequest();

        when(accountRepository.findById(1L)).thenReturn(Optional.of(mockAccount));
        when(tripGroupRepository.findById(5L)).thenReturn(Optional.of(mockTripGroup));
        when(pollMapper.toEntity(request)).thenReturn(mockPoll);
        when(pollRepository.save(any(Poll.class))).thenReturn(mockPoll);

        Long pollId = pollService.createPoll(1L, 5L, request);

        assertThat(pollId).isEqualTo(10L);
        verify(pollRepository, times(1)).save(any(Poll.class));
    }

    @Test
    void whenUpdatePoll_thenSuccess() {
        UpdatePollRequest request = new UpdatePollRequest();

        when(pollRepository.findById(10L)).thenReturn(Optional.of(mockPoll));
        when(pollRepository.save(any(Poll.class))).thenReturn(mockPoll);

        pollService.updatePoll(10L, request);

        verify(pollMapper, times(1)).updateEntityFromRequest(request, mockPoll);
        verify(pollRepository, times(1)).save(mockPoll);
    }

    @Test
    void whenDeletePoll_thenSuccess() {
        when(pollRepository.findById(10L)).thenReturn(Optional.of(mockPoll));

        pollService.deletePoll(10L);

        verify(pollRepository, times(1)).delete(mockPoll);
    }

    @Test
    void whenCreatePollOption_thenReturnOptionId() {
        when(pollRepository.findById(10L)).thenReturn(Optional.of(mockPoll));
        when(pollOptionRepository.save(any(PollOption.class))).thenAnswer(invocation -> {
            PollOption opt = invocation.getArgument(0);
            opt.setId(20L);
            return opt;
        });

        Long optionId = pollService.createPollOption(10L, "New Option");

        assertThat(optionId).isEqualTo(20L);
        verify(pollOptionRepository, times(1)).save(any(PollOption.class));
    }

    @Test
    void whenGetPollOptions_thenReturnList() {
        mockPoll.setOptions(List.of(mockPollOption));
        when(pollRepository.findById(10L)).thenReturn(Optional.of(mockPoll));

        List<PollOption> options = pollService.getPollOptions(10L);

        assertThat(options).hasSize(1);
        assertThat(options.get(0).getOptionText()).isEqualTo("Option A");
    }

    @Test
    void whenUpdatePollOption_thenSuccess() {
        when(pollOptionRepository.findById(20L)).thenReturn(Optional.of(mockPollOption));
        when(pollOptionRepository.save(any(PollOption.class))).thenReturn(mockPollOption);

        pollService.updatePollOption(20L, "Updated Option Text");

        assertThat(mockPollOption.getOptionText()).isEqualTo("Updated Option Text");
        verify(pollOptionRepository, times(1)).save(mockPollOption);
    }

    @Test
    void whenDeletePollOption_thenSuccess() {
        when(pollOptionRepository.findById(20L)).thenReturn(Optional.of(mockPollOption));

        pollService.deletePollOption(20L);

        verify(pollOptionRepository, times(1)).delete(mockPollOption);
    }

    @Test
    void whenCastVoteNew_thenSaveVote() {
        when(accountRepository.findById(1L)).thenReturn(Optional.of(mockAccount));
        when(pollOptionRepository.findById(20L)).thenReturn(Optional.of(mockPollOption));
        when(pollVoteRepository.findByVoterIdAndPollOption_Poll_Id(1L, 10L)).thenReturn(Optional.empty());

        pollService.castVote(1L, 20L);

        verify(pollVoteRepository, times(1)).save(any(PollVote.class));
    }

    @Test
    void whenCastVoteExisting_thenUpdateVote() {
        PollVote existingVote = new PollVote();
        existingVote.setId(100L);
        existingVote.setVoter(mockAccount);
        existingVote.setPollOption(mockPollOption);

        when(accountRepository.findById(1L)).thenReturn(Optional.of(mockAccount));
        when(pollOptionRepository.findById(20L)).thenReturn(Optional.of(mockPollOption));
        when(pollVoteRepository.findByVoterIdAndPollOption_Poll_Id(1L, 10L)).thenReturn(Optional.of(existingVote));

        pollService.castVote(1L, 20L);

        verify(pollVoteRepository, times(1)).save(existingVote);
    }

    @Test
    void whenRemoveVote_thenDeleteVote() {
        PollVote vote = new PollVote();
        vote.setId(100L);

        when(pollVoteRepository.findByVoterIdAndPollOption_Poll_Id(1L, 10L)).thenReturn(Optional.of(vote));

        pollService.removeVote(1L, 10L);

        verify(pollVoteRepository, times(1)).delete(vote);
    }

    @Test
    void whenGetVotesForOption_thenReturnDtoList() {
        PollVote vote = new PollVote();
        vote.setId(100L);
        vote.setVoter(mockAccount);
        mockPollOption.setVotes(List.of(vote));

        when(pollOptionRepository.findById(20L)).thenReturn(Optional.of(mockPollOption));

        List<PollVoteDto> voteDtos = pollService.getVotesForOption(20L);

        assertThat(voteDtos).hasSize(1);
        assertThat(voteDtos.get(0).getVoterId()).isEqualTo(1L);
        assertThat(voteDtos.get(0).getVoterUsername()).isEqualTo("testUser");
    }
}