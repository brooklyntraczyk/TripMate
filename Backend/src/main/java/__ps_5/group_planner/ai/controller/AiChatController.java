package __ps_5.group_planner.ai.controller;

import __ps_5.group_planner.account.security.accounts.AccountDetails;
import __ps_5.group_planner.ai.dto.AiChatMessageDto;
import __ps_5.group_planner.ai.request.CompromiseRequest;
import __ps_5.group_planner.ai.request.CreateAiChatMessageRequest;
import __ps_5.group_planner.ai.request.ItineraryRequest;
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
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api/ai/chat")
@RequiredArgsConstructor
@Tag(name = "AI Chat Controller", description = "Endpoints for managing AI chat interactions")
public class AiChatController {
    private final AiChatService aiChatService;

    private String getAuthenticatedUsername(AccountDetails currentUser) {
        if (currentUser == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "User is not authenticated");
        }
        return currentUser.getUsername();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get chat by id", description = "Given a chat interaction ID, gets the stored prompt and response")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200",
                    description = "Chat found",
                    content = @Content(schema = @Schema(implementation = AiChatMessageDto.class))),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Unauthorized"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Chat not found")
    })
    public ResponseEntity<ApiResponse> getChatById(@PathVariable Long id, @AuthenticationPrincipal AccountDetails currentUser) {
        getAuthenticatedUsername(currentUser);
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
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Unauthorized"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Account not found")
    })
    public ResponseEntity<ApiResponse> getAllUserChats(@AuthenticationPrincipal AccountDetails currentUser) {
        try {
            String username = getAuthenticatedUsername(currentUser);
            List<AiChatMessageDto> chats = aiChatService.getAllUserChats(username);
            return ResponseEntity.ok(new ApiResponse("User chat history found", chats));
        } catch (EntityNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiResponse(e.getMessage(), null));
        }
    }

    @PostMapping
    @Operation(summary = "Create an AI chat interaction", description = "Given a create chat request payload, queries the AI, and saves the conversation history.")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200",
                    description = "Chat created successfully",
                    content = @Content(schema = @Schema(implementation = AiChatMessageDto.class))),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Unauthorized"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Account not found")
    })
    public ResponseEntity<ApiResponse> createChat(
            @Valid @RequestBody CreateAiChatMessageRequest request,
            @AuthenticationPrincipal AccountDetails currentUser) {
        try {
            String username = getAuthenticatedUsername(currentUser);
            AiChatMessageDto chatDto = aiChatService.createChat(request, username);
            return ResponseEntity.ok(new ApiResponse("AI chat interaction created successfully", chatDto));
        } catch (EntityNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiResponse(e.getMessage(), null));
        }
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update an AI chat message", description = "Given a chat ID and update request body, updates the query and refreshes the AI response.")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Chat updated successfully"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Unauthorized"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "You do not have permission to update this chat"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Chat not found")
    })
    public ResponseEntity<ApiResponse> updateChat(
            @PathVariable Long id,
            @RequestBody UpdateAiChatMessageRequest request,
            @AuthenticationPrincipal AccountDetails currentUser) {
        try {
            String username = getAuthenticatedUsername(currentUser);
            AiChatMessageDto updated = aiChatService.updateChat(id, request, username);
            return ResponseEntity.ok(new ApiResponse("AI chat update was successful", updated));
        } catch (EntityNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiResponse(e.getMessage(), null));
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiResponse(e.getMessage(), null));
        }
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete an AI chat interaction", description = "Given a chat ID, deletes the saved chat record.")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Chat deletion success"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Unauthorized"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "You do not have permission to delete this chat"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Chat not found")
    })
    public ResponseEntity<ApiResponse> deleteChatById(
            @PathVariable Long id,
            @AuthenticationPrincipal AccountDetails currentUser) {
        try {
            String username = getAuthenticatedUsername(currentUser);
            aiChatService.deleteChatById(id, username);
            return ResponseEntity.ok(new ApiResponse("AI chat message was deleted", null));
        } catch (EntityNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiResponse(e.getMessage(), null));
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiResponse(e.getMessage(), null));
        }
    }

    @GetMapping("/suggestions")
    @Operation(summary = "Get destination suggestions", description = "Given a destination, returns activity suggestions and saves them to user history")
    public ResponseEntity<ApiResponse> getSuggestions(
            @RequestParam String destination,
            @AuthenticationPrincipal AccountDetails currentUser) {
        try {
            String username = getAuthenticatedUsername(currentUser);
            AiChatMessageDto savedChat = aiChatService.getSuggestionsAndSave(destination, username);
            return ResponseEntity.ok(new ApiResponse("Destination suggestions retrieved and saved successfully", savedChat));
        } catch (EntityNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiResponse(e.getMessage(), null));
        }
    }

    @GetMapping("/packing-list")
    @Operation(summary = "Generate packing list", description = "Given a destination, season, and activity type, returns a packing list and saves it to user history")
    public ResponseEntity<ApiResponse> getPackingList(
            @RequestParam String destination,
            @RequestParam String season,
            @RequestParam String activityType,
            @AuthenticationPrincipal AccountDetails currentUser) {
        try {
            String username = getAuthenticatedUsername(currentUser);
            AiChatMessageDto savedChat = aiChatService.getPackingListAndSave(destination, season, activityType, username);
            return ResponseEntity.ok(new ApiResponse("Packing list generated and saved successfully", savedChat));
        } catch (EntityNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiResponse(e.getMessage(), null));
        }
    }

    @PostMapping("/itinerary")
    @Operation(summary = "Generate itinerary", description = "Given an itinerary request, creates an itinerary and saves it to user history")
    public ResponseEntity<ApiResponse> generateItinerary(
            @RequestBody ItineraryRequest request,
            @AuthenticationPrincipal AccountDetails currentUser) {
        try {
            String username = getAuthenticatedUsername(currentUser);
            AiChatMessageDto savedChat = aiChatService.generateItineraryAndSave(request, username);
            return ResponseEntity.ok(new ApiResponse("Itinerary generated and saved successfully", savedChat));
        } catch (EntityNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiResponse(e.getMessage(), null));
        }
    }

    @PostMapping("/compromise")
    @Operation(summary = "Resolve travel compromise", description = "Given a compromise request, mediates conflicting group ideas and saves the result to user history")
    public ResponseEntity<ApiResponse> resolveCompromise(
            @RequestBody CompromiseRequest request,
            @AuthenticationPrincipal AccountDetails currentUser) {
        try {
            String username = getAuthenticatedUsername(currentUser);
            AiChatMessageDto savedChat = aiChatService.resolveCompromiseAndSave(request, username);
            return ResponseEntity.ok(new ApiResponse("Compromise suggestions generated and saved successfully", savedChat));
        } catch (EntityNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiResponse(e.getMessage(), null));
        }
    }
}