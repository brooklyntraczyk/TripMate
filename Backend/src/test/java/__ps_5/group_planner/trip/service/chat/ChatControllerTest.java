package __ps_5.group_planner.trip.service.chat;

import __ps_5.group_planner.account.entity.Account;
import __ps_5.group_planner.account.enums.Role;
import __ps_5.group_planner.account.security.accounts.AccountDetails;
import __ps_5.group_planner.chat.controller.ChatController;
import __ps_5.group_planner.chat.dto.ChatDto;
import __ps_5.group_planner.chat.dto.MessageDto;
import __ps_5.group_planner.chat.enums.ChatType;
import __ps_5.group_planner.chat.service.ChatService;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ChatController.class)
@EnableMethodSecurity
public class ChatControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ChatService chatService;

    @Autowired
    private ObjectMapper objectMapper;

    private AccountDetails userDetails;
    private ChatDto chatDto;

    @BeforeEach
    void setUp() {
        Account account = new Account();
        account.setId(1L);
        account.setUsername("testUser");
        account.setRole(Role.USER);
        userDetails = AccountDetails.build(account);

        chatDto = new ChatDto();
        chatDto.setId(50L);
        chatDto.setType(ChatType.GROUP);
        chatDto.setName("Crew");
        chatDto.setParticipants(List.of("testUser", "bob"));
    }

    private String json(Map<String, Object> body) throws Exception {
        return objectMapper.writeValueAsString(body);
    }

    @Test
    void whenGetMyChats_thenReturnChats() throws Exception {
        when(chatService.getChatsForUser(1L)).thenReturn(List.of(chatDto));

        mockMvc.perform(get("/chats").with(user(userDetails)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Chats found"))
                .andExpect(jsonPath("$.data[0].name").value("Crew"));
    }

    @Test
    void whenGetMessageHistory_thenReturnMessages() throws Exception {
        MessageDto message = new MessageDto();
        message.setMessageId(5L);
        message.setContent("hi");
        when(chatService.getMessageHistory(50L, 1L)).thenReturn(List.of(message));

        mockMvc.perform(get("/chats/50/messages").with(user(userDetails)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Message history found"))
                .andExpect(jsonPath("$.data[0].content").value("hi"));
    }

    @Test
    void whenGetMessageHistoryForUnknownChat_thenReturn404() throws Exception {
        when(chatService.getMessageHistory(99L, 1L)).thenThrow(new EntityNotFoundException("Chat with id 99 was not found"));

        mockMvc.perform(get("/chats/99/messages").with(user(userDetails)))
                .andExpect(status().isNotFound());
    }

    @Test
    void whenGetMessageHistoryAsNonParticipant_thenReturn403() throws Exception {
        when(chatService.getMessageHistory(50L, 1L)).thenThrow(new AccessDeniedException("You are not a participant of this chat"));

        mockMvc.perform(get("/chats/50/messages").with(user(userDetails)))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.message").value("You are not a participant of this chat"));
    }

    @Test
    void whenCreateDirectChat_thenReturnChat() throws Exception {
        when(chatService.createDirectChat(1L, "bob")).thenReturn(chatDto);

        mockMvc.perform(post("/chats/direct")
                        .with(user(userDetails))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of("username", "bob"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Direct chat ready"))
                .andExpect(jsonPath("$.data.id").value(50L));
    }

    @Test
    void whenCreateDirectChatWithBlankUsername_thenReturn400() throws Exception {
        mockMvc.perform(post("/chats/direct")
                        .with(user(userDetails))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of("username", " "))))
                .andExpect(status().isBadRequest());

        verify(chatService, never()).createDirectChat(any(), any());
    }

    @Test
    void whenCreateDirectChatWithYourself_thenReturn400() throws Exception {
        when(chatService.createDirectChat(1L, "testUser"))
                .thenThrow(new IllegalArgumentException("You cannot start a chat with yourself"));

        mockMvc.perform(post("/chats/direct")
                        .with(user(userDetails))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of("username", "testUser"))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("You cannot start a chat with yourself"));
    }

    @Test
    void whenCreateDirectChatWithUnknownUser_thenReturn404() throws Exception {
        when(chatService.createDirectChat(1L, "ghost")).thenThrow(new EntityNotFoundException("User ghost was not found"));

        mockMvc.perform(post("/chats/direct")
                        .with(user(userDetails))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of("username", "ghost"))))
                .andExpect(status().isNotFound());
    }

    @Test
    void whenCreateGroupChat_thenReturnChat() throws Exception {
        when(chatService.createGroupChat(1L, "Crew", List.of("bob"))).thenReturn(chatDto);

        mockMvc.perform(post("/chats/group")
                        .with(user(userDetails))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of("name", "Crew", "usernames", List.of("bob")))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Group chat created"));
    }

    @Test
    void whenCreateGroupChatWithoutName_thenReturn400() throws Exception {
        mockMvc.perform(post("/chats/group")
                        .with(user(userDetails))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of("name", "", "usernames", List.of("bob")))))
                .andExpect(status().isBadRequest());
    }

    @Test
    void whenCreateGroupChatWithTooLongName_thenReturn400() throws Exception {
        mockMvc.perform(post("/chats/group")
                        .with(user(userDetails))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of("name", "n".repeat(101), "usernames", List.of("bob")))))
                .andExpect(status().isBadRequest());
    }

    @Test
    void whenCreateGroupChatWithEmptyUserList_thenReturn400() throws Exception {
        mockMvc.perform(post("/chats/group")
                        .with(user(userDetails))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of("name", "Crew", "usernames", List.of()))))
                .andExpect(status().isBadRequest());

        verify(chatService, never()).createGroupChat(any(), any(), any());
    }

    @Test
    void whenCreateGroupChatWithUnknownUser_thenReturn404() throws Exception {
        when(chatService.createGroupChat(1L, "Crew", List.of("ghost"))).thenThrow(new EntityNotFoundException("User ghost was not found"));

        mockMvc.perform(post("/chats/group")
                        .with(user(userDetails))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of("name", "Crew", "usernames", List.of("ghost")))))
                .andExpect(status().isNotFound());
    }

    @Test
    void whenGetOrCreateTripGroupChat_thenReturnChat() throws Exception {
        when(chatService.getOrCreateTripGroupChat(1L, 10L)).thenReturn(chatDto);

        mockMvc.perform(post("/chats/group/10").with(user(userDetails)).with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Trip group chat ready"));
    }

    @Test
    void whenGetOrCreateTripGroupChatForUnknownGroup_thenReturn404() throws Exception {
        when(chatService.getOrCreateTripGroupChat(1L, 99L)).thenThrow(new EntityNotFoundException("Group with id 99 was not found"));

        mockMvc.perform(post("/chats/group/99").with(user(userDetails)).with(csrf()))
                .andExpect(status().isNotFound());
    }

    @Test
    void whenGetOrCreateTripGroupChatAsNonMember_thenReturn403() throws Exception {
        when(chatService.getOrCreateTripGroupChat(1L, 10L)).thenThrow(new AccessDeniedException("You are not a member of this group"));

        mockMvc.perform(post("/chats/group/10").with(user(userDetails)).with(csrf()))
                .andExpect(status().isForbidden());
    }

    @Test
    void whenAddParticipant_thenReturnChat() throws Exception {
        when(chatService.addParticipant(50L, 1L, "carol")).thenReturn(chatDto);

        mockMvc.perform(post("/chats/50/participants")
                        .with(user(userDetails))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of("username", "carol"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("User added to chat"));
    }

    @Test
    void whenAddParticipantAlreadyInChat_thenReturn400() throws Exception {
        when(chatService.addParticipant(50L, 1L, "bob")).thenThrow(new IllegalArgumentException("bob is already in this chat"));

        mockMvc.perform(post("/chats/50/participants")
                        .with(user(userDetails))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of("username", "bob"))))
                .andExpect(status().isBadRequest());
    }

    @Test
    void whenAddParticipantAsNonParticipant_thenReturn403() throws Exception {
        when(chatService.addParticipant(50L, 1L, "carol")).thenThrow(new AccessDeniedException("denied"));

        mockMvc.perform(post("/chats/50/participants")
                        .with(user(userDetails))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of("username", "carol"))))
                .andExpect(status().isForbidden());
    }

    @Test
    void whenAddParticipantToUnknownChat_thenReturn404() throws Exception {
        when(chatService.addParticipant(99L, 1L, "carol")).thenThrow(new EntityNotFoundException("missing"));

        mockMvc.perform(post("/chats/99/participants")
                        .with(user(userDetails))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of("username", "carol"))))
                .andExpect(status().isNotFound());
    }

    @Test
    void whenAddParticipantWithBlankUsername_thenReturn400() throws Exception {
        mockMvc.perform(post("/chats/50/participants")
                        .with(user(userDetails))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of("username", ""))))
                .andExpect(status().isBadRequest());
    }

    @Test
    void whenLeaveChat_thenReturnSuccess() throws Exception {
        doNothing().when(chatService).leaveChat(50L, 1L);

        mockMvc.perform(delete("/chats/50/participants/me").with(user(userDetails)).with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("You left the chat"));

        verify(chatService, times(1)).leaveChat(50L, 1L);
    }

    @Test
    void whenLeaveChatNotFound_thenReturn404() throws Exception {
        doThrow(new EntityNotFoundException("missing")).when(chatService).leaveChat(99L, 1L);

        mockMvc.perform(delete("/chats/99/participants/me").with(user(userDetails)).with(csrf()))
                .andExpect(status().isNotFound());
    }

    @Test
    void whenLeaveChatAsNonParticipant_thenReturn403() throws Exception {
        doThrow(new AccessDeniedException("denied")).when(chatService).leaveChat(50L, 1L);

        mockMvc.perform(delete("/chats/50/participants/me").with(user(userDetails)).with(csrf()))
                .andExpect(status().isForbidden());
    }

    @Test
    void whenLeaveDirectChat_thenReturn400() throws Exception {
        doThrow(new IllegalArgumentException("This is a direct chat, it has no members to change"))
                .when(chatService).leaveChat(51L, 1L);

        mockMvc.perform(delete("/chats/51/participants/me").with(user(userDetails)).with(csrf()))
                .andExpect(status().isBadRequest());
    }

    @Test
    void whenEditMessage_thenReturnUpdatedMessage() throws Exception {
        MessageDto dto = new MessageDto();
        dto.setMessageId(5L);
        dto.setContent("new text");
        when(chatService.editMessage(5L, 1L, "new text")).thenReturn(dto);

        mockMvc.perform(put("/chats/messages/5")
                        .with(user(userDetails))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of("content", "new text"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Message updated"))
                .andExpect(jsonPath("$.data.content").value("new text"));
    }

    @Test
    void whenEditMessageWithBlankContent_thenReturn400() throws Exception {
        mockMvc.perform(put("/chats/messages/5")
                        .with(user(userDetails))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of("content", "  "))))
                .andExpect(status().isBadRequest());

        verify(chatService, never()).editMessage(any(), any(), any());
    }

    @Test
    void whenEditMessageWithTooLongContent_thenReturn400() throws Exception {
        mockMvc.perform(put("/chats/messages/5")
                        .with(user(userDetails))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of("content", "x".repeat(2001)))))
                .andExpect(status().isBadRequest());
    }

    @Test
    void whenEditSomeoneElsesMessage_thenReturn403() throws Exception {
        when(chatService.editMessage(5L, 1L, "hacked")).thenThrow(new AccessDeniedException("You can only edit your own messages"));

        mockMvc.perform(put("/chats/messages/5")
                        .with(user(userDetails))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of("content", "hacked"))))
                .andExpect(status().isForbidden());
    }

    @Test
    void whenEditUnknownMessage_thenReturn404() throws Exception {
        when(chatService.editMessage(99L, 1L, "x")).thenThrow(new EntityNotFoundException("missing"));

        mockMvc.perform(put("/chats/messages/99")
                        .with(user(userDetails))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of("content", "x"))))
                .andExpect(status().isNotFound());
    }

    @Test
    void whenDeleteMessage_thenReturnSuccess() throws Exception {
        doNothing().when(chatService).deleteMessage(5L, 1L);

        mockMvc.perform(delete("/chats/messages/5").with(user(userDetails)).with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Message deleted"));
    }

    @Test
    void whenDeleteSomeoneElsesMessage_thenReturn403() throws Exception {
        doThrow(new AccessDeniedException("denied")).when(chatService).deleteMessage(5L, 1L);

        mockMvc.perform(delete("/chats/messages/5").with(user(userDetails)).with(csrf()))
                .andExpect(status().isForbidden());
    }

    @Test
    void whenDeleteUnknownMessage_thenReturn404() throws Exception {
        doThrow(new EntityNotFoundException("missing")).when(chatService).deleteMessage(99L, 1L);

        mockMvc.perform(delete("/chats/messages/99").with(user(userDetails)).with(csrf()))
                .andExpect(status().isNotFound());
    }
}
