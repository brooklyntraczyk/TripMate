package __ps_5.group_planner.trip.service.ai;

import __ps_5.group_planner.account.repository.AccountRepository;
import __ps_5.group_planner.ai.repository.AiChatMessageRepository;
import __ps_5.group_planner.ai.request.CompromiseRequest;
import __ps_5.group_planner.ai.request.CreateAiChatMessageRequest;
import __ps_5.group_planner.ai.request.ItineraryRequest;
import __ps_5.group_planner.ai.request.UpdateAiChatMessageRequest;
import __ps_5.group_planner.trip.service.JwtTestHelper;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.model.Generation;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;

import java.util.List;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.notNullValue;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class AiChatControllerSystemTest {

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
                    String reply = "Stubbed AI reply for: " + text.substring(0, previewLen);
                    return new ChatResponse(List.of(new Generation(new AssistantMessage(reply))));
                }

                @Override
                public org.springframework.ai.chat.prompt.ChatOptions getDefaultOptions() {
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
    private AccountRepository accountRepository;

    @Autowired
    private AiChatMessageRepository aiChatMessageRepository;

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
    void whenCreatingUpdatingAndDeletingChat_thenHistoryPersistsAndCleansUp() throws JSONException {
        String user = uniqueName("aiChatUser");
        String token = jwtHelper.obtainJwt(user);

        long chatId = -1L;
        try {
            String initialMsg = uniqueName("Plan a 3-day alpine loop");
            CreateAiChatMessageRequest createReq = new CreateAiChatMessageRequest();
            createReq.setMessage(initialMsg);

            Response createResp = given()
                    .header("Authorization", "Bearer " + token)
                    .contentType(ContentType.JSON)
                    .body(createReq)
                    .when()
                    .post("/api/ai/chat");

            createResp.then()
                    .statusCode(200)
                    .body("data.id", notNullValue())
                    .body("data.userMessage", equalTo(initialMsg));

            chatId = new JSONObject(createResp.getBody().asString()).getJSONObject("data").getLong("id");
            assertTrue(chatId > 0);
            assertTrue(aiChatMessageRepository.findById(chatId).isPresent());

            given()
                    .header("Authorization", "Bearer " + token)
                    .when()
                    .get("/api/ai/chat/" + chatId)
                    .then()
                    .statusCode(200)
                    .body("data.id", equalTo((int) chatId))
                    .body("data.userMessage", equalTo(initialMsg));

            Response myChatsResp = given()
                    .header("Authorization", "Bearer " + token)
                    .when()
                    .get("/api/ai/chat/my-chats");
            myChatsResp.then().statusCode(200);
            assertNotNull(findObjectById(
                    new JSONObject(myChatsResp.getBody().asString()).getJSONArray("data"),
                    chatId
            ));

            String updatedMsg = uniqueName("Plan a 4-day alpine loop with lakes");
            UpdateAiChatMessageRequest updateReq = new UpdateAiChatMessageRequest();
            updateReq.setMessage(updatedMsg);

            given()
                    .header("Authorization", "Bearer " + token)
                    .contentType(ContentType.JSON)
                    .body(updateReq)
                    .when()
                    .put("/api/ai/chat/" + chatId)
                    .then()
                    .statusCode(200)
                    .body("data.id", equalTo((int) chatId))
                    .body("data.userMessage", equalTo(updatedMsg));

            given()
                    .header("Authorization", "Bearer " + token)
                    .when()
                    .delete("/api/ai/chat/" + chatId)
                    .then()
                    .statusCode(200);

            assertFalse(aiChatMessageRepository.findById(chatId).isPresent());
            chatId = -1L;
        } finally {
            deleteChatQuietly(token, chatId);
        }
    }

    // Test Origin: AI-Assisted (Tool: Gemini 3.8 Flash on Antigravity)
    @Test
    void whenNonOwnerMutatesChatOrUnauthenticatedAccessesEndpoints_thenRejected() throws JSONException {
        String owner = uniqueName("aiOwner");
        String otherUser = uniqueName("aiOther");
        String ownerToken = jwtHelper.obtainJwt(owner);
        String otherToken = jwtHelper.obtainJwt(otherUser);

        CreateAiChatMessageRequest createReq = new CreateAiChatMessageRequest();
        createReq.setMessage(uniqueName("Private itinerary draft"));

        Response createResp = given()
                .header("Authorization", "Bearer " + ownerToken)
                .contentType(ContentType.JSON)
                .body(createReq)
                .when()
                .post("/api/ai/chat");

        createResp.then().statusCode(200);
        long chatId = new JSONObject(createResp.getBody().asString()).getJSONObject("data").getLong("id");

        try {
            UpdateAiChatMessageRequest tamperReq = new UpdateAiChatMessageRequest();
            tamperReq.setMessage("Tampered message");

            given()
                    .header("Authorization", "Bearer " + otherToken)
                    .contentType(ContentType.JSON)
                    .body(tamperReq)
                    .when()
                    .put("/api/ai/chat/" + chatId)
                    .then()
                    .statusCode(403);

            given()
                    .header("Authorization", "Bearer " + otherToken)
                    .when()
                    .delete("/api/ai/chat/" + chatId)
                    .then()
                    .statusCode(403);

            assertTrue(aiChatMessageRepository.findById(chatId).isPresent());

            given().when().get("/api/ai/chat/my-chats").then().statusCode(401);
            given().when().get("/api/ai/chat/" + chatId).then().statusCode(401);
            given().contentType(ContentType.JSON).body(createReq).when().post("/api/ai/chat").then().statusCode(401);
            given().contentType(ContentType.JSON).body(tamperReq).when().put("/api/ai/chat/" + chatId).then().statusCode(401);
            given().when().delete("/api/ai/chat/" + chatId).then().statusCode(401);
        } finally {
            deleteChatQuietly(ownerToken, chatId);
        }
    }

    // Test Origin: AI-Assisted (Tool: Gemini 3.8 Flash on Antigravity)
    @Test
    void whenCallingSuggestionsPackingItineraryAndCompromise_thenEntriesPersistInUserHistory() throws Exception {
        String user = uniqueName("aiToolsUser");
        String token = jwtHelper.obtainJwt(user);

        long suggestionsId = -1L;
        long packingId = -1L;
        long itineraryId = -1L;
        long compromiseId = -1L;

        try {
            Response suggResp = given()
                    .header("Authorization", "Bearer " + token)
                    .queryParam("destination", "Glacier National Park")
                    .when()
                    .get("/api/ai/chat/suggestions");
            suggResp.then().statusCode(200).body("data.id", notNullValue());
            suggestionsId = new JSONObject(suggResp.getBody().asString()).getJSONObject("data").getLong("id");

            Response packResp = given()
                    .header("Authorization", "Bearer " + token)
                    .queryParam("destination", "Banff")
                    .queryParam("season", "Summer")
                    .queryParam("activityType", "Backpacking")
                    .when()
                    .get("/api/ai/chat/packing-list");
            packResp.then().statusCode(200).body("data.id", notNullValue());
            packingId = new JSONObject(packResp.getBody().asString()).getJSONObject("data").getLong("id");

            ItineraryRequest itinReq = new ItineraryRequest();
            itinReq.setDestination("Zion National Park");
            itinReq.setDays(3);
            itinReq.setInterests("Scenic hikes and photography");

            Response itinResp = given()
                    .header("Authorization", "Bearer " + token)
                    .contentType(ContentType.JSON)
                    .body(itinReq)
                    .when()
                    .post("/api/ai/chat/itinerary");
            itinResp.then().statusCode(200).body("data.id", notNullValue());
            itineraryId = new JSONObject(itinResp.getBody().asString()).getJSONObject("data").getLong("id");

            CompromiseRequest compReq = new CompromiseRequest();
            compReq.setConflictingIdeas(String.valueOf(List.of("Alpine hiking", "Relaxed town days")));

            Response compResp = given()
                    .header("Authorization", "Bearer " + token)
                    .contentType(ContentType.JSON)
                    .body(compReq)
                    .when()
                    .post("/api/ai/chat/compromise");
            compResp.then().statusCode(200).body("data.id", notNullValue());
            compromiseId = new JSONObject(compResp.getBody().asString()).getJSONObject("data").getLong("id");

            Response historyResp = given()
                    .header("Authorization", "Bearer " + token)
                    .when()
                    .get("/api/ai/chat/my-chats");
            historyResp.then().statusCode(200);
            JSONArray chats = new JSONObject(historyResp.getBody().asString()).getJSONArray("data");

            assertNotNull(findObjectById(chats, suggestionsId));
            assertNotNull(findObjectById(chats, packingId));
            assertNotNull(findObjectById(chats, itineraryId));
            assertNotNull(findObjectById(chats, compromiseId));
        } finally {
            deleteChatQuietly(token, suggestionsId);
            deleteChatQuietly(token, packingId);
            deleteChatQuietly(token, itineraryId);
            deleteChatQuietly(token, compromiseId);
        }
    }

    // Test Origin: AI-Assisted (Tool: Gemini 3.8 Flash on Antigravity)
    @Test
    void whenOperatingOnMissingChatId_thenReturnsNotFound() throws JSONException {
        String user = uniqueName("aiMissingUser");
        String token = jwtHelper.obtainJwt(user);
        long missingId = 999_999_999L;

        given()
                .header("Authorization", "Bearer " + token)
                .when()
                .get("/api/ai/chat/" + missingId)
                .then()
                .statusCode(404)
                .body("data", equalTo(null));

        UpdateAiChatMessageRequest updateReq = new UpdateAiChatMessageRequest();
        updateReq.setMessage("Missing chat message");

        given()
                .header("Authorization", "Bearer " + token)
                .contentType(ContentType.JSON)
                .body(updateReq)
                .when()
                .put("/api/ai/chat/" + missingId)
                .then()
                .statusCode(404);

        given()
                .header("Authorization", "Bearer " + token)
                .when()
                .delete("/api/ai/chat/" + missingId)
                .then()
                .statusCode(404);
    }

    private String uniqueName(String prefix) {
        return prefix + "_" + RUN_ID + "_" + SEQ.getAndIncrement();
    }

    private JSONObject findObjectById(JSONArray array, long targetId) throws JSONException {
        for (int i = 0; i < array.length(); i++) {
            JSONObject obj = array.getJSONObject(i);
            if (obj.optLong("id", -1L) == targetId) {
                return obj;
            }
        }
        return null;
    }

    private void deleteChatQuietly(String token, long chatId) {
        if (chatId > 0) {
            given()
                    .header("Authorization", "Bearer " + token)
                    .when()
                    .delete("/api/ai/chat/" + chatId);
        }
    }
}