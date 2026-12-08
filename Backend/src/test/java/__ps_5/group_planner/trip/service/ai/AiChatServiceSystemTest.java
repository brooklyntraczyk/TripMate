package __ps_5.group_planner.trip.service.ai;

import __ps_5.group_planner.account.repository.AccountRepository;
import __ps_5.group_planner.ai.dto.AiChatMessageDto;
import __ps_5.group_planner.ai.entity.AiChatMessage;
import __ps_5.group_planner.ai.repository.AiChatMessageRepository;
import __ps_5.group_planner.ai.request.CompromiseRequest;
import __ps_5.group_planner.ai.request.CreateAiChatMessageRequest;
import __ps_5.group_planner.ai.request.ItineraryRequest;
import __ps_5.group_planner.ai.request.UpdateAiChatMessageRequest;
import __ps_5.group_planner.ai.service.AiChatService;
import __ps_5.group_planner.trip.service.JwtTestHelper;
import io.restassured.RestAssured;
import jakarta.persistence.EntityNotFoundException;
import org.json.JSONException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.model.Generation;
import org.springframework.ai.chat.prompt.ChatOptions;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.security.access.AccessDeniedException;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class AiChatServiceSystemTest {

    private static final AtomicInteger SEQ = new AtomicInteger(1);
    private static final String RUN_ID = UUID.randomUUID().toString().substring(0, 8);

    @TestConfiguration
    static class StubAiConfig {
        @Bean
        @Primary
        ChatModel stubChatModel() {
            return new ChatModel() {
                @Override
                public ChatResponse call(Prompt prompt) {
                    String text = (prompt != null && prompt.getInstructions() != null)
                            ? prompt.getInstructions().toString()
                            : "stubbed response";
                    int previewLen = Math.min(text.length(), 120);
                    String reply = "Stubbed service reply for: " + text.substring(0, previewLen);
                    return new ChatResponse(List.of(new Generation(new AssistantMessage(reply))));
                }

                @Override
                public ChatOptions getDefaultOptions() {
                    return null;
                }
            };
        }

        @Bean
        @Primary
        ChatClient.Builder stubChatClientBuilder(ChatModel stubChatModel) {
            return ChatClient.builder(stubChatModel);
        }
    }

    @Autowired
    private AiChatService aiChatService;

    @Autowired
    private AiChatMessageRepository aiChatMessageRepository;

    @Autowired
    private AccountRepository accountRepository;

    @LocalServerPort
    private int port;

    private JwtTestHelper jwtHelper;

    @BeforeEach
    void setUp() {
        RestAssured.baseURI = "http://localhost";
        RestAssured.port = port;
        jwtHelper = new JwtTestHelper(accountRepository);
    }

    // Test Origin: AI-Assisted (Tool: Gemini 3.8 Flash on Antigravity)
    @Test
    void whenCreatingReadingUpdatingAndDeletingChat_thenServicePersistsAndRefreshesState() throws JSONException {
        String username = uniqueName("svcChatUser");
        jwtHelper.obtainJwt(username);

        Long chatId = null;
        try {
            String initialQuery = uniqueName("Find weekend cabin trips");
            CreateAiChatMessageRequest createReq = new CreateAiChatMessageRequest();
            createReq.setMessage(initialQuery);

            AiChatMessageDto created = aiChatService.createChat(createReq, username);
            assertNotNull(created);
            assertNotNull(created.getId());
            chatId = created.getId();

            assertEquals(initialQuery, created.getUserMessage());
            assertNotNull(created.getAiMessage());
            assertFalse(created.getAiMessage().isBlank());
            assertNotNull(created.getTimestamp());

            AiChatMessageDto fetched = aiChatService.getChatById(chatId);
            assertEquals(chatId, fetched.getId());
            assertEquals(initialQuery, fetched.getUserMessage());

            List<AiChatMessageDto> userChats = aiChatService.getAllUserChats(username);
            Long finalChatId = chatId;
            assertTrue(userChats.stream().anyMatch(c -> c.getId().equals(finalChatId)));

            LocalDateTime beforeUpdate = created.getTimestamp();
            String updatedQuery = uniqueName("Find weekend cabin trips with hot tub");
            UpdateAiChatMessageRequest updateReq = new UpdateAiChatMessageRequest();
            updateReq.setMessage(updatedQuery);

            AiChatMessageDto updated = aiChatService.updateChat(chatId, updateReq, username);
            assertEquals(chatId, updated.getId());
            assertEquals(updatedQuery, updated.getUserMessage());
            assertNotNull(updated.getAiMessage());
            assertNotNull(updated.getTimestamp());
            assertFalse(updated.getTimestamp().isBefore(beforeUpdate));

            AiChatMessage persisted = aiChatMessageRepository.findById(chatId).orElseThrow();
            assertEquals(updatedQuery, persisted.getUserMessage());

            aiChatService.deleteChatById(chatId, username);
            assertFalse(aiChatMessageRepository.findById(chatId).isPresent());
            chatId = null;
        } finally {
            deleteQuietly(chatId, username);
        }
    }

    // Test Origin: AI-Assisted (Tool: Gemini 3.8 Flash on Antigravity)
    @Test
    void whenNonOwnerUpdatesOrDeletesChat_thenThrowsAccessDenied() throws JSONException {
        String owner = uniqueName("svcOwner");
        String intruder = uniqueName("svcIntruder");
        jwtHelper.obtainJwt(owner);
        jwtHelper.obtainJwt(intruder);

        CreateAiChatMessageRequest createReq = new CreateAiChatMessageRequest();
        createReq.setMessage(uniqueName("Owner private prompt"));
        AiChatMessageDto created = aiChatService.createChat(createReq, owner);
        Long chatId = created.getId();

        try {
            UpdateAiChatMessageRequest updateReq = new UpdateAiChatMessageRequest();
            updateReq.setMessage("Unauthorized edit");

            assertThrows(AccessDeniedException.class,
                    () -> aiChatService.updateChat(chatId, updateReq, intruder));

            assertThrows(AccessDeniedException.class,
                    () -> aiChatService.deleteChatById(chatId, intruder));

            assertTrue(aiChatMessageRepository.findById(chatId).isPresent());
        } finally {
            deleteQuietly(chatId, owner);
        }
    }

    // Test Origin: AI-Assisted (Tool: Gemini 3.8 Flash on Antigravity)
    @Test
    void whenRunningSpecializedAiHelpers_thenMessagesAreSavedInChronologicalOrder() throws JSONException {
        String username = uniqueName("svcSpecialUser");
        jwtHelper.obtainJwt(username);

        Long suggId = null;
        Long packId = null;
        Long itinId = null;
        Long compId = null;

        try {
            AiChatMessageDto sugg = aiChatService.getSuggestionsAndSave("Moab", username);
            suggId = sugg.getId();
            assertTrue(sugg.getUserMessage().contains("Moab"));
            assertNotNull(sugg.getAiMessage());

            AiChatMessageDto pack = aiChatService.getPackingListAndSave("Olympic National Park", "Autumn", "Hiking", username);
            packId = pack.getId();
            assertTrue(pack.getUserMessage().contains("Olympic National Park"));
            assertNotNull(pack.getAiMessage());

            ItineraryRequest itinReq = new ItineraryRequest();
            itinReq.setDestination("Sedona");
            itinReq.setDays(4);
            itinReq.setInterests("Red rock trails and stargazing");
            AiChatMessageDto itin = aiChatService.generateItineraryAndSave(itinReq, username);
            itinId = itin.getId();
            assertTrue(itin.getUserMessage().contains("Sedona"));
            assertNotNull(itin.getAiMessage());

            CompromiseRequest compReq = new CompromiseRequest();
            compReq.setConflictingIdeas(List.of("Kayaking", "Museums").toString());
            AiChatMessageDto comp = aiChatService.resolveCompromiseAndSave(compReq, username);
            compId = comp.getId();
            assertTrue(comp.getUserMessage().contains("Kayaking"));
            assertNotNull(comp.getAiMessage());

            List<AiChatMessageDto> history = aiChatService.getAllUserChats(username);
            Long finalSuggId = suggId;
            Long finalPackId = packId;
            Long finalItinId = itinId;
            Long finalCompId = compId;
            List<Long> idsInOrder = history.stream()
                    .map(AiChatMessageDto::getId)
                    .filter(id -> id.equals(finalSuggId) || id.equals(finalPackId) || id.equals(finalItinId) || id.equals(finalCompId))
                    .toList();

            assertEquals(List.of(suggId, packId, itinId, compId), idsInOrder);
        } finally {
            deleteQuietly(suggId, username);
            deleteQuietly(packId, username);
            deleteQuietly(itinId, username);
            deleteQuietly(compId, username);
        }
    }

    // Test Origin: AI-Assisted (Tool: Gemini 3.8 Flash on Antigravity)
    @Test
    void whenEntityOrAccountDoesNotExist_thenThrowsEntityNotFoundException() {
        long missingId = 999_999_999L;
        String missingUser = "missing_user_" + RUN_ID + "_" + SEQ.getAndIncrement();

        assertThrows(EntityNotFoundException.class, () -> aiChatService.getChatById(missingId));
        assertThrows(EntityNotFoundException.class, () -> aiChatService.getAllUserChats(missingUser));

        CreateAiChatMessageRequest createReq = new CreateAiChatMessageRequest();
        createReq.setMessage("Hello");
        assertThrows(EntityNotFoundException.class, () -> aiChatService.createChat(createReq, missingUser));

        UpdateAiChatMessageRequest updateReq = new UpdateAiChatMessageRequest();
        updateReq.setMessage("Updated");
        assertThrows(EntityNotFoundException.class, () -> aiChatService.updateChat(missingId, updateReq, missingUser));

        assertThrows(EntityNotFoundException.class, () -> aiChatService.deleteChatById(missingId, missingUser));
        assertThrows(EntityNotFoundException.class, () -> aiChatService.saveSpecializedChat("q", "a", missingUser));
    }

    private String uniqueName(String prefix) {
        return prefix + "_" + RUN_ID + "_" + SEQ.getAndIncrement();
    }

    private void deleteQuietly(Long chatId, String ownerUsername) {
        if (chatId != null && aiChatMessageRepository.existsById(chatId)) {
            try {
                aiChatService.deleteChatById(chatId, ownerUsername);
            } catch (Exception ignored) {
                aiChatMessageRepository.deleteById(chatId);
            }
        }
    }
}