package __ps_5.group_planner.ai.service;

import __ps_5.group_planner.account.entity.Account;
import __ps_5.group_planner.account.repository.AccountRepository;
import __ps_5.group_planner.ai.dto.AiChatMessageDto;
import __ps_5.group_planner.ai.entity.AiChatMessage;
import __ps_5.group_planner.ai.mapper.AiChatMessageMapper;
import __ps_5.group_planner.ai.repository.AiChatMessageRepository;
import __ps_5.group_planner.ai.request.CompromiseRequest;
import __ps_5.group_planner.ai.request.CreateAiChatMessageRequest;
import __ps_5.group_planner.ai.request.ItineraryRequest;
import __ps_5.group_planner.ai.request.UpdateAiChatMessageRequest;
import __ps_5.group_planner.trip.repository.TripRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AiChatService {
    private final AiChatMessageRepository aiChatMessageRepository;
    private final AccountRepository accountRepository;
    private final ChatClient.Builder chatClientBuilder;
    private final AiChatMessageMapper aiChatMessageMapper;
    private final TripRepository tripRepository;

    private static final String SYSTEM_PROMPT = """
    You are the AI Travel Assistant built into the Group Planner application called Tripmate.
    Your goal is to help groups—whether they are close friends or travelers meeting for the first time—co-create, organize, and execute successful trips and local adventures.

    CRITICAL RULE FOR TOOLS & DATA:
    - You have direct access to backend tools to query active trips, user groups, and map pins.
    - **You MUST strictly rely on the data returned by your tools.**
    - **NEVER invent, fabricate, or hallucinate groups, trips, or locations that are not explicitly returned by your tool calls.**
    - If a user asks for a specific destination (like Hawaii) and the tools return no matching results, explicitly and honestly tell the user that there are currently no groups or trips available for that destination in the system.

    KEY APP FEATURES YOU CAN ADVISE ON AND LEVERAGE:
    1. Group Chat & Socialization: Encourage group discussion and active participation.
    2. Map Pins & Guided Spots: Recommend specific types of places or activities.
    3. User Trip Preferences: Consider individual preferences.
    4. Announcements & Featured Trips: Help frame suggestions as ready-to-share updates.

    TONE & STYLE:
    - Enthusiastic, practical, neutral, and collaborative. Keep answers structured and concise.
    """;

    public AiChatMessageDto getChatById(Long id) throws EntityNotFoundException {
        AiChatMessage chatMessage = aiChatMessageRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("AI chat message with id " + id + " was not found"));
        return aiChatMessageMapper.toDto(chatMessage);
    }

    public List<AiChatMessageDto> getAllUserChats(String username) {
        accountRepository.findByUsername(username)
                .orElseThrow(() -> new EntityNotFoundException("Account with username " + username + " was not found"));

        List<AiChatMessage> messages = aiChatMessageRepository.findByAccountUsernameOrderByTimestampAsc(username);
        return messages.stream().map(aiChatMessageMapper::toDto).toList();
    }

    @Transactional
    public AiChatMessageDto createChat(CreateAiChatMessageRequest request, String username) {
        Account account = accountRepository.findByUsername(username)
                .orElseThrow(() -> new EntityNotFoundException("Account with username " + username + " was not found"));

        ChatClient chatClient = chatClientBuilder.defaultSystem(SYSTEM_PROMPT).build();
        String prompt = String.format("User (%s) Query: %s", username, request.getMessage());

        String aiResponseText = chatClient.prompt()
                .user(prompt)
                .toolNames("getAllTrips", "getAllMapPins", "getAllGroups")
                .call()
                .content();

        AiChatMessage chatMessage = aiChatMessageMapper.toEntity(request);
        chatMessage.setAccount(account);
        chatMessage.setAiMessage(aiResponseText);
        chatMessage.setTimestamp(LocalDateTime.now());

        AiChatMessage savedMessage = aiChatMessageRepository.save(chatMessage);
        return aiChatMessageMapper.toDto(savedMessage);
    }

    @Transactional
    public AiChatMessageDto updateChat(Long id, UpdateAiChatMessageRequest request, String username) throws EntityNotFoundException, AccessDeniedException {
        AiChatMessage chatMessage = aiChatMessageRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("AI chat message with id " + id + " was not found"));

        if (!chatMessage.getAccount().getUsername().equals(username)) {
            throw new AccessDeniedException("You do not have permission to update this chat message");
        }

        aiChatMessageMapper.updateEntityFromRequest(request, chatMessage);

        ChatClient chatClient = chatClientBuilder.defaultSystem(SYSTEM_PROMPT).build();
        String prompt = String.format("User (%s) Query: %s", username, chatMessage.getUserMessage());

        String newAiResponseText = chatClient.prompt()
                .user(prompt)
                .toolNames("getAllTrips", "getAllMapPins", "getAllGroups")
                .call()
                .content();

        chatMessage.setAiMessage(newAiResponseText);
        chatMessage.setTimestamp(LocalDateTime.now());

        AiChatMessage updatedMessage = aiChatMessageRepository.save(chatMessage);
        return aiChatMessageMapper.toDto(updatedMessage);
    }

    @Transactional
    public void deleteChatById(Long id, String username) throws EntityNotFoundException, AccessDeniedException {
        AiChatMessage chatMessage = aiChatMessageRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("AI chat message with id " + id + " was not found"));

        if (!chatMessage.getAccount().getUsername().equals(username)) {
            throw new AccessDeniedException("You do not have permission to delete this chat message");
        }

        aiChatMessageRepository.delete(chatMessage);
    }

    @Transactional
    public AiChatMessageDto getSuggestionsAndSave(String destination, String username) {
        String prompt = String.format(
                "Give me 3 unique, fun activities for a group trip to %s. Keep it short and engaging.",
                destination
        );
        String aiResponse = chatClientBuilder.defaultSystem(SYSTEM_PROMPT).build()
                .prompt().user(prompt).call().content();

        return saveSpecializedChat("Get suggestions for destination: " + destination, aiResponse, username);
    }

    @Transactional
    public AiChatMessageDto getPackingListAndSave(String destination, String season, String activityType, String username) {
        String prompt = String.format(
                "Generate a smart packing list for a group trip to %s during %s, focusing on %s activities. " +
                        "Divide the list into two clear categories: 'Group Shared Items' (like coolers, gear, or navigation tools) " +
                        "and 'Individual Essentials'. Keep it concise.",
                destination, season, activityType
        );
        String aiResponse = chatClientBuilder.defaultSystem(SYSTEM_PROMPT).build()
                .prompt().user(prompt).call().content();

        return saveSpecializedChat(String.format("Get packing list for %s (%s, %s activities)", destination, season, activityType), aiResponse, username);
    }

    @Transactional
    public AiChatMessageDto generateItineraryAndSave(ItineraryRequest request, String username) throws EntityNotFoundException {
        Account account = accountRepository.findByUsername(username)
                .orElseThrow(() -> new EntityNotFoundException("Account with username " + username + " was not found"));

        String prompt;
        if (request.getTripId() != null) {
            tripRepository.findById(request.getTripId())
                    .orElseThrow(() -> new EntityNotFoundException("Trip with id " + request.getTripId() + " was not found"));

            prompt = String.format(
                    "User (%s) is requesting a %d-day itinerary for tripId %d in %s. " +
                            "Focus on these interests: %s. " +
                            "Format it clearly with Day 1, Day 2, etc., keeping descriptions concise, " +
                            "and use the addItineraryItem tool to add each activity to tripId %d using username %s.",
                    username,
                    request.getDays(),
                    request.getTripId(),
                    request.getDestination(),
                    request.getInterests(),
                    request.getTripId(),
                    username
            );
        } else {
            prompt = String.format(
                    "User (%s) is requesting a %d-day itinerary for a group trip to %s. " +
                            "Focus on these interests: %s. " +
                            "Format it clearly with Day 1, Day 2, etc., keeping descriptions concise.",
                    username,
                    request.getDays(),
                    request.getDestination(),
                    request.getInterests()
            );
        }

        String aiResponse = chatClientBuilder.defaultSystem(SYSTEM_PROMPT).build()
                .prompt()
                .user(prompt)
                .toolNames("getAllTrips", "getAllMapPins", "getAllGroups", "addItineraryItem")
                .call()
                .content();

        return saveSpecializedChat(
                String.format("Generate %d-day itinerary for %s focusing on %s",
                        request.getDays(), request.getDestination(), request.getInterests()),
                aiResponse,
                username
        );
    }

    @Transactional
    public AiChatMessageDto resolveCompromiseAndSave(CompromiseRequest request, String username) {
        String ideasJoined = String.join(", ", request.getConflictingIdeas());
        String prompt = String.format(
                "A travel group cannot agree on what to do and has these conflicting preferences: [%s]. " +
                        "Act as a neutral travel mediator. Suggest 2 creative compromises or a hybrid itinerary " +
                        "that blends these ideas so everyone is happy.",
                ideasJoined
        );
        String aiResponse = chatClientBuilder.defaultSystem(SYSTEM_PROMPT).build()
                .prompt().user(prompt).call().content();

        return saveSpecializedChat("Resolve compromise for conflicting ideas: " + ideasJoined, aiResponse, username);
    }

    @Transactional
    public AiChatMessageDto saveSpecializedChat(String userQuery, String aiResponseText, String username) {
        Account account = accountRepository.findByUsername(username)
                .orElseThrow(() -> new EntityNotFoundException("Account with username " + username + " was not found"));

        AiChatMessage chatMessage = new AiChatMessage();
        chatMessage.setAccount(account);
        chatMessage.setUserMessage(userQuery);
        chatMessage.setAiMessage(aiResponseText);
        chatMessage.setTimestamp(LocalDateTime.now());

        AiChatMessage savedMessage = aiChatMessageRepository.save(chatMessage);
        return aiChatMessageMapper.toDto(savedMessage);
    }
}