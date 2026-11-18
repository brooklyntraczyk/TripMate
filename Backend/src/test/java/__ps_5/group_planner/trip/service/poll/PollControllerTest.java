package __ps_5.group_planner.trip.service.poll;

import __ps_5.group_planner.account.entity.Account;
import __ps_5.group_planner.account.enums.Role;
import __ps_5.group_planner.account.security.accounts.AccountDetails;
import __ps_5.group_planner.polls.controller.PollController;
import __ps_5.group_planner.polls.dto.PollDto;
import __ps_5.group_planner.polls.dto.PollVoteDto;
import __ps_5.group_planner.polls.entity.PollOption;
import __ps_5.group_planner.polls.request.CreatePollRequest;
import __ps_5.group_planner.polls.request.UpdatePollRequest;
import __ps_5.group_planner.polls.service.PollService;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(PollController.class)
@EnableMethodSecurity
public class PollControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private PollService pollService;

    @Autowired
    private ObjectMapper objectMapper;

    private AccountDetails userDetails;
    private PollDto mockPollDto;
    private PollOption mockPollOption;

    @BeforeEach
    void setUp() {
        Account account = new Account();
        account.setId(1L);
        account.setUsername("testUser");
        account.setRole(Role.USER);
        userDetails = AccountDetails.build(account);

        mockPollDto = new PollDto();
        mockPollDto.setId(10L);

        mockPollOption = new PollOption();
        mockPollOption.setId(20L);
        mockPollOption.setOptionText("Option A");
    }

    @Test
    @WithMockUser
    void whenGetPollById_thenReturnPoll() throws Exception {
        when(pollService.getPollById(10L)).thenReturn(mockPollDto);

        mockMvc.perform(get("/poll/10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Poll successfully found"))
                .andExpect(jsonPath("$.data.id").value(10L));

        verify(pollService, times(1)).getPollById(10L);
    }

    @Test
    @WithMockUser
    void whenGetPollByIdNotFound_thenReturn404() throws Exception {
        when(pollService.getPollById(99L)).thenThrow(new EntityNotFoundException("Poll not found"));

        mockMvc.perform(get("/poll/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Poll not found"));
    }

    @Test
    @WithMockUser
    void whenGetAllPolls_thenReturnList() throws Exception {
        when(pollService.getAllPolls()).thenReturn(List.of(mockPollDto));

        mockMvc.perform(get("/poll/all"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("All polls were found"))
                .andExpect(jsonPath("$.data").isArray());

        verify(pollService, times(1)).getAllPolls();
    }

    @Test
    @WithMockUser
    void whenCreatePoll_thenReturnCreatedId() throws Exception {
        CreatePollRequest request = new CreatePollRequest();

        when(pollService.createPoll(eq(1L), eq(5L), any(CreatePollRequest.class))).thenReturn(10L);

        mockMvc.perform(post("/poll/group/5")
                        .with(user(userDetails))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Poll successfully created"))
                .andExpect(jsonPath("$.data").value(10L));

        verify(pollService, times(1)).createPoll(eq(1L), eq(5L), any(CreatePollRequest.class));
    }

    @Test
    @WithMockUser
    void whenUpdatePoll_thenReturnSuccess() throws Exception {
        UpdatePollRequest request = new UpdatePollRequest();

        doNothing().when(pollService).updatePoll(eq(10L), any(UpdatePollRequest.class));

        mockMvc.perform(put("/poll/10")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Poll with id 10 was successfully updated"));

        verify(pollService, times(1)).updatePoll(eq(10L), any(UpdatePollRequest.class));
    }

    @Test
    @WithMockUser
    void whenDeletePoll_thenReturnSuccess() throws Exception {
        doNothing().when(pollService).deletePoll(10L);

        mockMvc.perform(delete("/poll/10")
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Poll with id 10 was successfully removed"));

        verify(pollService, times(1)).deletePoll(10L);
    }

    @Test
    @WithMockUser
    void whenCreatePollOption_thenReturnOptionId() throws Exception {
        when(pollService.createPollOption(10L, "New Option")).thenReturn(20L);

        mockMvc.perform(post("/poll/10/options")
                        .param("optionText", "New Option")
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Poll option successfully created"))
                .andExpect(jsonPath("$.data").value(20L));

        verify(pollService, times(1)).createPollOption(10L, "New Option");
    }

    @Test
    @WithMockUser
    void whenGetPollOptions_thenReturnList() throws Exception {
        when(pollService.getPollOptions(10L)).thenReturn(List.of(mockPollOption));

        mockMvc.perform(get("/poll/10/options"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Poll options successfully found"))
                .andExpect(jsonPath("$.data").isArray());

        verify(pollService, times(1)).getPollOptions(10L);
    }

    @Test
    @WithMockUser
    void whenUpdatePollOption_thenReturnSuccess() throws Exception {
        doNothing().when(pollService).updatePollOption(20L, "Updated Text");

        mockMvc.perform(put("/poll/options/20")
                        .param("newOptionText", "Updated Text")
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Poll option with id 20 was successfully updated"));

        verify(pollService, times(1)).updatePollOption(20L, "Updated Text");
    }

    @Test
    @WithMockUser
    void whenDeletePollOption_thenReturnSuccess() throws Exception {
        doNothing().when(pollService).deletePollOption(20L);

        mockMvc.perform(delete("/poll/options/20")
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Poll option with id 20 was successfully removed"));

        verify(pollService, times(1)).deletePollOption(20L);
    }

    @Test
    @WithMockUser
    void whenCastVote_thenReturnSuccess() throws Exception {
        doNothing().when(pollService).castVote(1L, 20L);

        mockMvc.perform(post("/poll/options/20/vote")
                        .with(user(userDetails))
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Vote successfully cast"));

        verify(pollService, times(1)).castVote(1L, 20L);
    }

    @Test
    @WithMockUser
    void whenRemoveVote_thenReturnSuccess() throws Exception {
        doNothing().when(pollService).removeVote(1L, 10L);

        mockMvc.perform(delete("/poll/10/vote")
                        .with(user(userDetails))
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Vote successfully removed"));

        verify(pollService, times(1)).removeVote(1L, 10L);
    }

    @Test
    @WithMockUser
    void whenGetVotesForOption_thenReturnList() throws Exception {
        PollVoteDto voteDto = new PollVoteDto();
        voteDto.setId(100L);
        voteDto.setVoterId(1L);

        when(pollService.getVotesForOption(20L)).thenReturn(List.of(voteDto));

        mockMvc.perform(get("/poll/options/20/votes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Votes successfully found"))
                .andExpect(jsonPath("$.data").isArray());

        verify(pollService, times(1)).getVotesForOption(20L);
    }
}