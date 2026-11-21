package __ps_5.group_planner.trip.service.ai;

import __ps_5.group_planner.account.entity.Account;
import __ps_5.group_planner.account.enums.Role;
import __ps_5.group_planner.account.security.accounts.AccountDetails;
import __ps_5.group_planner.ai.controller.AiChatController;
import __ps_5.group_planner.ai.dto.AiChatMessageDto;
import __ps_5.group_planner.ai.request.CompromiseRequest;
import __ps_5.group_planner.ai.request.CreateAiChatMessageRequest;
import __ps_5.group_planner.ai.request.ItineraryRequest;
import __ps_5.group_planner.ai.request.UpdateAiChatMessageRequest;
import __ps_5.group_planner.ai.service.AiChatService;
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

@WebMvcTest(AiChatController.class)
@EnableMethodSecurity
public class AiChatControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private AiChatService aiChatService;

    @Autowired
    private ObjectMapper objectMapper;

    private AccountDetails userDetails;
    private AiChatMessageDto mockChatDto;

    @BeforeEach
    void setUp() {
        Account account = new Account();
        account.setId(1L);
        account.setUsername("testUser");
        account.setRole(Role.USER);
        userDetails = AccountDetails.build(account);

        mockChatDto = new AiChatMessageDto();
        mockChatDto.setId(10L);
        mockChatDto.setUserMessage("Test query");
        mockChatDto.setAiMessage("Test AI response");
    }

    @Test
    @WithMockUser
    void whenGetChatById_thenReturnChat() throws Exception {
        when(aiChatService.getChatById(10L)).thenReturn(mockChatDto);

        mockMvc.perform(get("/api/ai/chat/10")
                        .with(user(userDetails)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("AI chat found"))
                .andExpect(jsonPath("$.data.id").value(10L));

        verify(aiChatService, times(1)).getChatById(10L);
    }

    @Test
    @WithMockUser
    void whenGetChatByIdNotFound_thenReturn404() throws Exception {
        when(aiChatService.getChatById(99L)).thenThrow(new EntityNotFoundException("Not found"));

        mockMvc.perform(get("/api/ai/chat/99")
                        .with(user(userDetails)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Chat message with id 99 was not found"));
    }

    @Test
    @WithMockUser
    void whenGetAllUserChats_thenReturnList() throws Exception {
        when(aiChatService.getAllUserChats("testUser")).thenReturn(List.of(mockChatDto));

        mockMvc.perform(get("/api/ai/chat/my-chats")
                        .with(user(userDetails)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("User chat history found"))
                .andExpect(jsonPath("$.data").isArray());

        verify(aiChatService, times(1)).getAllUserChats("testUser");
    }

    @Test
    @WithMockUser
    void whenCreateChat_thenReturnSuccess() throws Exception {
        CreateAiChatMessageRequest request = new CreateAiChatMessageRequest();
        request.setMessage("Hello AI");

        when(aiChatService.createChat(any(CreateAiChatMessageRequest.class), eq("testUser"))).thenReturn(mockChatDto);

        mockMvc.perform(post("/api/ai/chat")
                        .with(user(userDetails))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("AI chat interaction created successfully"))
                .andExpect(jsonPath("$.data.id").value(10L));

        verify(aiChatService, times(1)).createChat(any(CreateAiChatMessageRequest.class), eq("testUser"));
    }

    @Test
    @WithMockUser
    void whenUpdateChat_thenReturnSuccess() throws Exception {
        UpdateAiChatMessageRequest request = new UpdateAiChatMessageRequest();
        request.setMessage("Updated query");

        when(aiChatService.updateChat(eq(10L), any(UpdateAiChatMessageRequest.class), eq("testUser"))).thenReturn(mockChatDto);

        mockMvc.perform(put("/api/ai/chat/10")
                        .with(user(userDetails))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("AI chat update was successful"));

        verify(aiChatService, times(1)).updateChat(eq(10L), any(UpdateAiChatMessageRequest.class), eq("testUser"));
    }

    @Test
    @WithMockUser
    void whenDeleteChatById_thenReturnSuccess() throws Exception {
        doNothing().when(aiChatService).deleteChatById(10L, "testUser");

        mockMvc.perform(delete("/api/ai/chat/10")
                        .with(user(userDetails))
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("AI chat message was deleted"));

        verify(aiChatService, times(1)).deleteChatById(10L, "testUser");
    }

    @Test
    @WithMockUser
    void whenGetSuggestions_thenReturnSuccess() throws Exception {
        when(aiChatService.getSuggestionsAndSave("Paris", "testUser")).thenReturn(mockChatDto);

        mockMvc.perform(get("/api/ai/chat/suggestions")
                        .param("destination", "Paris")
                        .with(user(userDetails)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Destination suggestions retrieved and saved successfully"));

        verify(aiChatService, times(1)).getSuggestionsAndSave("Paris", "testUser");
    }

    @Test
    @WithMockUser
    void whenGetPackingList_thenReturnSuccess() throws Exception {
        when(aiChatService.getPackingListAndSave("Paris", "Summer", "Hiking", "testUser")).thenReturn(mockChatDto);

        mockMvc.perform(get("/api/ai/chat/packing-list")
                        .param("destination", "Paris")
                        .param("season", "Summer")
                        .param("activityType", "Hiking")
                        .with(user(userDetails)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Packing list generated and saved successfully"));

        verify(aiChatService, times(1)).getPackingListAndSave("Paris", "Summer", "Hiking", "testUser");
    }

    @Test
    @WithMockUser
    void whenGenerateItinerary_thenReturnSuccess() throws Exception {
        ItineraryRequest request = new ItineraryRequest();
        request.setDays(3);
        request.setDestination("Paris");
        request.setInterests("Wine Tasting");

        when(aiChatService.generateItineraryAndSave(any(ItineraryRequest.class), eq("testUser"))).thenReturn(mockChatDto);

        mockMvc.perform(post("/api/ai/chat/itinerary")
                        .with(user(userDetails))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Itinerary generated and saved successfully"));

        verify(aiChatService, times(1)).generateItineraryAndSave(any(ItineraryRequest.class), eq("testUser"));
    }

    @Test
    @WithMockUser
    void whenResolveCompromise_thenReturnSuccess() throws Exception {
        CompromiseRequest request = new CompromiseRequest();
        request.setConflictingIdeas(String.valueOf(List.of("Museums", "Beaches")));

        when(aiChatService.resolveCompromiseAndSave(any(CompromiseRequest.class), eq("testUser"))).thenReturn(mockChatDto);

        mockMvc.perform(post("/api/ai/chat/compromise")
                        .with(user(userDetails))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Compromise suggestions generated and saved successfully"));

        verify(aiChatService, times(1)).resolveCompromiseAndSave(any(CompromiseRequest.class), eq("testUser"));
    }
}