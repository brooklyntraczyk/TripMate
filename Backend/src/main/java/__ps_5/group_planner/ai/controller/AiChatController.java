package __ps_5.group_planner.ai.controller;

import __ps_5.group_planner.account.security.accounts.AccountDetails;
import __ps_5.group_planner.ai.dto.AiChatMessageDto;
import __ps_5.group_planner.ai.request.CreateAiChatMessageRequest;
import __ps_5.group_planner.ai.request.UpdateAiChatMessageRequest;
import __ps_5.group_planner.ai.service.AiChatService;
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
@RequestMapping("/api/ai/chats")
@RequiredArgsConstructor
@Tag(name = "AI Chat Controller", description = "Endpoints for managing AI chat interactions")
public class AiChatController {

    private final AiChatService aiChatService;

    @PostMapping
    @Operation(summary = "Create an AI chat interaction", description = "Given a create chat request payload, queries the AI, and saves the conversation history.")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200",
                    description = "Chat created successfully",
                    content = @Content(schema = @Schema(implementation = AiChatMessageDto.class))),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Account not found")
    })
    public ResponseEntity<ApiResponse> createChat(
            @Valid @RequestBody CreateAiChatMessageRequest request,
            @AuthenticationPrincipal AccountDetails currentUser) {
        try {
            String username = currentUser != null ? currentUser.getUsername() : "Anonymous";
            AiChatMessageDto chatDto = aiChatService.createChat(request, username);
            return ResponseEntity.ok(new ApiResponse("AI chat interaction created successfully", chatDto));
        } catch (EntityNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiResponse(e.getMessage(), null));
        }
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get chat by id", description = "Given a chat interaction ID, gets the stored prompt and response")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200",
                    description = "Chat found",
                    content = @Content(schema = @Schema(implementation = AiChatMessageDto.class))),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Chat not found")
    })
    public ResponseEntity<ApiResponse> getChatById(@PathVariable Long id) {
        try {
            AiChatMessageDto chatDto = aiChatService.getChatById(id);
            return ResponseEntity.ok(new ApiResponse("AI chat found", chatDto));
        } catch (EntityNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new ApiResponse("Chat message with id " + id + " was not found", null));
        }
    }

    @GetMapping("/my-chats")
    @Operation(summary = "Get all user chats", description = "Gets all chat history entries for the authenticated user")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200",
                    description = "Chats found",
                    content = @Content(schema = @Schema(implementation = AiChatMessageDto.class, type = "array"))),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Account not found")
    })
    public ResponseEntity<ApiResponse> getAllUserChats(@AuthenticationPrincipal AccountDetails currentUser) {
        try {
            String username = currentUser != null ? currentUser.getUsername() : "Anonymous";
            List<AiChatMessageDto> chats = aiChatService.getAllUserChats(username);
            return ResponseEntity.ok(new ApiResponse("User chat history found", chats));
        } catch (EntityNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiResponse(e.getMessage(), null));
        }
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update an AI chat message", description = "Given a chat ID and update request body, updates the query and refreshes the AI response.")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Chat updated successfully"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Chat not found"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "You do not have permission to update this chat")
    })
    public ResponseEntity<ApiResponse> updateChat(
            @PathVariable Long id,
            @RequestBody UpdateAiChatMessageRequest request,
            @AuthenticationPrincipal AccountDetails currentUser) {
        try {
            String username = currentUser != null ? currentUser.getUsername() : "Anonymous";
            AiChatMessageDto updated = aiChatService.updateChat(id, request, username);
            return ResponseEntity.ok(new ApiResponse("AI chat update was successful", updated));
        } catch (EntityNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiResponse(e.getMessage(), null));
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiResponse(e.getMessage(), null));
        }
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete an AI chat interaction", description = "Given a chat ID and verification, deletes the saved chat record.")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Chat deletion success"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Chat not found"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "You do not have permission to delete this chat")
    })
    public ResponseEntity<ApiResponse> deleteChatById(
            @PathVariable Long id,
            @AuthenticationPrincipal AccountDetails currentUser) {
        try {
            String username = currentUser != null ? currentUser.getUsername() : "Anonymous";
            aiChatService.deleteChatById(id, username);
            return ResponseEntity.ok(new ApiResponse("AI chat message was deleted", null));
        } catch (EntityNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiResponse(e.getMessage(), null));
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiResponse(e.getMessage(), null));
        }
    }

//    @GetMapping("/suggestions")
//    public String getSuggestions(@RequestParam String destination) {
//        String prompt = String.format(
//                "Give me 3 unique, fun activities for a group trip to %s. Keep it short and engaging.",
//                destination
//        );
//
//        return ChatClient.create(chatModel).prompt().user(prompt).call().content();
//    }
//
//    @GetMapping("/packing-list")
//    public String getPackingList(
//            @RequestParam String destination,
//            @RequestParam String season,
//            @RequestParam String activityType) {
//        String prompt = String.format(
//                "Generate a smart packing list for a group trip to %s during %s, focusing on %s activities. " +
//                        "Divide the list into two clear categories: 'Group Shared Items' (like coolers, gear, or navigation tools) " +
//                        "and 'Individual Essentials'. Keep it concise.",
//                destination, season, activityType
//        );
//
//        return ChatClient.create(chatModel).prompt().user(prompt).call().content();
//    }
//
//    @PostMapping("/itinerary")
//    public String generateItinerary(@RequestBody ItineraryRequest request) {
//        String prompt = String.format(
//                "Create a %d-day itinerary for a group trip to %s. Focus on these interests: %s. " +
//                        "Format it clearly with Day 1, Day 2, etc., keeping descriptions concise.",
//                request.getDays(), request.getDestination(), request.getInterests()
//        );
//
//        return ChatClient.create(chatModel).prompt().user(prompt).call().content();
//    }
//
//    @PostMapping("/compromise")
//    public String resolveCompromise(@RequestBody CompromiseRequest request) {
//        String ideasJoined = String.join(", ", request.getConflictingIdeas());
//
//        String prompt = String.format(
//                "A travel group cannot agree on what to do and has these conflicting preferences: [%s]. " +
//                        "Act as a neutral travel mediator. Suggest 2 creative compromises or a hybrid itinerary " +
//                        "that blends these ideas so everyone is happy.",
//                ideasJoined
//        );
//
//        return ChatClient.create(chatModel).prompt().user(prompt).call().content();
//    }
}
