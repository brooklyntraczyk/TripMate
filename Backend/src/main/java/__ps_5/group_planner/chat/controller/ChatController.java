package __ps_5.group_planner.chat.controller;

import __ps_5.group_planner.account.security.accounts.AccountDetails;
import __ps_5.group_planner.chat.dto.ChatDto;
import __ps_5.group_planner.chat.dto.MessageDto;
import __ps_5.group_planner.chat.request.CreateDirectChatRequest;
import __ps_5.group_planner.chat.request.UpdateMessageRequest;
import __ps_5.group_planner.chat.service.ChatService;
import __ps_5.group_planner.response.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/chats")
@RequiredArgsConstructor
@Tag(name = "Chat Controller", description = "Endpoints for chats and message history")
public class ChatController {
    private final ChatService chatService;

    @GetMapping
    public ResponseEntity<ApiResponse> getMyChats(@AuthenticationPrincipal AccountDetails currentUser) {
        List<ChatDto> chats = chatService.getChatsForUser(currentUser.getId());
        return ResponseEntity.ok(new ApiResponse("Chats found", chats));
    }

    @GetMapping("/{chatId}/messages")
    public ResponseEntity<ApiResponse> getMessageHistory(
            @PathVariable Long chatId,
            @AuthenticationPrincipal AccountDetails currentUser) {
        try {
            List<MessageDto> messages = chatService.getMessageHistory(chatId, currentUser.getId());
            return ResponseEntity.ok(new ApiResponse("Message history found", messages));
        } catch (EntityNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiResponse(e.getMessage(), null));
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiResponse(e.getMessage(), null));
        }
    }

    @PostMapping("/direct")
    public ResponseEntity<ApiResponse> createDirectChat(
            @Valid @RequestBody CreateDirectChatRequest request,
            @AuthenticationPrincipal AccountDetails currentUser) {
        try {
            ChatDto chat = chatService.createDirectChat(currentUser.getId(), request.getUsername());
            return ResponseEntity.ok(new ApiResponse("Direct chat ready", chat));
        } catch (EntityNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiResponse(e.getMessage(), null));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new ApiResponse(e.getMessage(), null));
        }
    }
        @PutMapping("/messages/{messageId}")
        public ResponseEntity<ApiResponse> editMessage(
                @PathVariable Long messageId,
                @Valid @RequestBody UpdateMessageRequest request,
                @AuthenticationPrincipal AccountDetails currentUser) {
        try {
            MessageDto dto = chatService.editMessage(messageId, currentUser.getId(), request.getContent());
            return ResponseEntity.ok(new ApiResponse("Message updated", dto));
        } catch (EntityNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiResponse(e.getMessage(), null));
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiResponse(e.getMessage(), null));
        }
    }

    @DeleteMapping("/messages/{messageId}")
    public ResponseEntity<ApiResponse> deleteMessage(
            @PathVariable Long messageId,
            @AuthenticationPrincipal AccountDetails currentUser) {
        try {
            chatService.deleteMessage(messageId, currentUser.getId());
            return ResponseEntity.ok(new ApiResponse("Message deleted", null));
        } catch (EntityNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiResponse(e.getMessage(), null));
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiResponse(e.getMessage(), null));
        }
    }
}