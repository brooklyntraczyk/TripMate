package __ps_5.group_planner.chat.controller;

import __ps_5.group_planner.account.security.accounts.AccountDetails;
import __ps_5.group_planner.chat.dto.ChatDto;
import __ps_5.group_planner.chat.dto.MessageDto;
import __ps_5.group_planner.chat.request.AddParticipantRequest;
import __ps_5.group_planner.chat.request.CreateDirectChatRequest;
import __ps_5.group_planner.chat.request.CreateGroupChatRequest;
import __ps_5.group_planner.chat.request.UpdateMessageRequest;
import __ps_5.group_planner.chat.service.ChatService;
import __ps_5.group_planner.response.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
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
@Tag(name = "Chat Controller", description = "Endpoints for direct chats, group chats and message history")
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

    @Operation(summary = "Create a group chat", description = "Creates a named group chat with the logged-in user plus every listed username")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Group chat created", content = @Content(schema = @Schema(implementation = ChatDto.class))),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid request"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "A listed user was not found")
    })
    @PostMapping("/group")
    public ResponseEntity<ApiResponse> createGroupChat(
            @Valid @RequestBody CreateGroupChatRequest request,
            @AuthenticationPrincipal AccountDetails currentUser) {
        try {
            ChatDto chat = chatService.createGroupChat(currentUser.getId(), request.getName(), request.getUsernames());
            return ResponseEntity.ok(new ApiResponse("Group chat created", chat));
        } catch (EntityNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiResponse(e.getMessage(), null));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new ApiResponse(e.getMessage(), null));
        }
    }

    @Operation(summary = "Open the chat for a trip group", description = "Returns the chat for a trip group, creating it the first time and adding every current group member")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Trip group chat ready", content = @Content(schema = @Schema(implementation = ChatDto.class))),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Caller is not a member of the group"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Group not found")
    })
    @PostMapping("/group/{groupId}")
    public ResponseEntity<ApiResponse> getOrCreateTripGroupChat(
            @PathVariable Long groupId,
            @AuthenticationPrincipal AccountDetails currentUser) {
        try {
            ChatDto chat = chatService.getOrCreateTripGroupChat(currentUser.getId(), groupId);
            return ResponseEntity.ok(new ApiResponse("Trip group chat ready", chat));
        } catch (EntityNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiResponse(e.getMessage(), null));
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiResponse(e.getMessage(), null));
        }
    }

    @Operation(summary = "Add a user to a group chat", description = "Any participant can add another user to a group chat")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "User added", content = @Content(schema = @Schema(implementation = ChatDto.class))),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Direct chat, trip group chat or user already in chat"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Caller is not a participant"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Chat or user not found")
    })
    @PostMapping("/{chatId}/participants")
    public ResponseEntity<ApiResponse> addParticipant(
            @PathVariable Long chatId,
            @Valid @RequestBody AddParticipantRequest request,
            @AuthenticationPrincipal AccountDetails currentUser) {
        try {
            ChatDto chat = chatService.addParticipant(chatId, currentUser.getId(), request.getUsername());
            return ResponseEntity.ok(new ApiResponse("User added to chat", chat));
        } catch (EntityNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiResponse(e.getMessage(), null));
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiResponse(e.getMessage(), null));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new ApiResponse(e.getMessage(), null));
        }
    }

    @Operation(summary = "Leave a group chat", description = "Removes the logged-in user from a group chat")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Left the chat"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Direct chat or trip group chat"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Caller is not a participant"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Chat not found")
    })
    @DeleteMapping("/{chatId}/participants/me")
    public ResponseEntity<ApiResponse> leaveChat(
            @PathVariable Long chatId,
            @AuthenticationPrincipal AccountDetails currentUser) {
        try {
            chatService.leaveChat(chatId, currentUser.getId());
            return ResponseEntity.ok(new ApiResponse("You left the chat", null));
        } catch (EntityNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiResponse(e.getMessage(), null));
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiResponse(e.getMessage(), null));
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