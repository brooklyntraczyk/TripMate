package __ps_5.group_planner.trip.service.poll;

import __ps_5.group_planner.account.repository.AccountRepository;
import __ps_5.group_planner.group.repository.TripGroupRepository;
import __ps_5.group_planner.group.request.CreateTripGroupRequest;
import __ps_5.group_planner.polls.repository.PollOptionRepository;
import __ps_5.group_planner.polls.repository.PollRepository;
import __ps_5.group_planner.polls.request.CreatePollRequest;
import __ps_5.group_planner.polls.request.UpdatePollRequest;
import __ps_5.group_planner.trip.service.JwtTestHelper;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;

import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class PollControllerSystemTest {

    private static final AtomicInteger SEQ = new AtomicInteger(1);
    private static final String RUN_ID = UUID.randomUUID().toString().substring(0, 8);

    @Autowired
    private AccountRepository accountRepository;

    @Autowired
    private TripGroupRepository tripGroupRepository;

    @Autowired
    private PollRepository pollRepository;

    @Autowired
    private PollOptionRepository pollOptionRepository;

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
    void whenCreatingUpdatingAndDeletingPoll_thenLifecyclePersistsAndCleansUp() throws JSONException {
        String owner = uniqueName("pollOwner");
        String token = jwtHelper.obtainJwt(owner);
        long groupId = createGroup(token, uniqueName("Poll Group"), "PLL-LC-" + RUN_ID + "-" + SEQ.getAndIncrement());

        long pollId = -1L;
        try {
            String initialQuestion = uniqueName("Where should we camp?");
            String initialDesc = "Pick a campsite near water";
            pollId = createPoll(token, groupId, initialQuestion, initialDesc);
            assertTrue(pollId > 0);
            assertTrue(pollRepository.findById(pollId).isPresent());

            given()
                    .header("Authorization", "Bearer " + token)
                    .when()
                    .get("/poll/" + pollId)
                    .then()
                    .statusCode(200)
                    .body("data.id", equalTo((int) pollId))
                    .body("data.question", equalTo(initialQuestion))
                    .body("data.description", equalTo(initialDesc))
                    .body("data.tripGroupId", equalTo((int) groupId));

            Response groupPollsResp = given()
                    .header("Authorization", "Bearer " + token)
                    .when()
                    .get("/poll/group/" + groupId);
            groupPollsResp.then().statusCode(200);
            assertNotNull(findObjectById(
                    new JSONObject(groupPollsResp.getBody().asString()).getJSONArray("data"),
                    pollId
            ));

            Response allPollsResp = given()
                    .header("Authorization", "Bearer " + token)
                    .when()
                    .get("/poll/all");
            allPollsResp.then().statusCode(200);
            assertNotNull(findObjectById(
                    new JSONObject(allPollsResp.getBody().asString()).getJSONArray("data"),
                    pollId
            ));

            String updatedQuestion = uniqueName("Which trail should we hike?");
            String updatedDesc = "Day hike options under 8 miles";
            UpdatePollRequest updateReq = new UpdatePollRequest();
            updateReq.setQuestion(updatedQuestion);
            updateReq.setDescription(updatedDesc);

            given()
                    .header("Authorization", "Bearer " + token)
                    .contentType(ContentType.JSON)
                    .body(updateReq)
                    .when()
                    .put("/poll/" + pollId)
                    .then()
                    .statusCode(200);

            given()
                    .header("Authorization", "Bearer " + token)
                    .when()
                    .get("/poll/" + pollId)
                    .then()
                    .statusCode(200)
                    .body("data.question", equalTo(updatedQuestion))
                    .body("data.description", equalTo(updatedDesc));

            given()
                    .header("Authorization", "Bearer " + token)
                    .when()
                    .delete("/poll/" + pollId)
                    .then()
                    .statusCode(200);

            assertFalse(pollRepository.findById(pollId).isPresent());
            pollId = -1L;
        } finally {
            deletePollQuietly(token, pollId);
            deleteGroupQuietly(token, groupId);
        }
    }

    // Test Origin: AI-Assisted (Tool: Gemini 3.8 Flash on Antigravity)
    @Test
    void whenManagingPollOptions_thenCreateListUpdateAndDeleteReflectChanges() throws JSONException {
        String owner = uniqueName("optOwner");
        String token = jwtHelper.obtainJwt(owner);
        long groupId = createGroup(token, uniqueName("Option Group"), "PLL-OP-" + RUN_ID + "-" + SEQ.getAndIncrement());
        long pollId = createPoll(token, groupId, uniqueName("Pick a lodge"), "Lodging options");

        long optionId = -1L;
        try {
            optionId = createOption(token, pollId, "Timberline Lodge");
            assertTrue(optionId > 0);
            assertTrue(pollOptionRepository.findById(optionId).isPresent());

            Response listResp = given()
                    .header("Authorization", "Bearer " + token)
                    .when()
                    .get("/poll/" + pollId + "/options");
            listResp.then().statusCode(200);
            JSONObject listedOption = findObjectById(
                    new JSONObject(listResp.getBody().asString()).getJSONArray("data"),
                    optionId
            );
            assertNotNull(listedOption);
            assertEquals("Timberline Lodge", listedOption.getString("optionText"));

            given()
                    .header("Authorization", "Bearer " + token)
                    .queryParam("newOptionText", "Alta Lodge")
                    .when()
                    .put("/poll/options/" + optionId)
                    .then()
                    .statusCode(200);

            Response afterUpdateResp = given()
                    .header("Authorization", "Bearer " + token)
                    .when()
                    .get("/poll/" + pollId + "/options");
            afterUpdateResp.then().statusCode(200);
            JSONObject updatedOption = findObjectById(
                    new JSONObject(afterUpdateResp.getBody().asString()).getJSONArray("data"),
                    optionId
            );
            assertNotNull(updatedOption);
            assertEquals("Alta Lodge", updatedOption.getString("optionText"));

            given()
                    .header("Authorization", "Bearer " + token)
                    .when()
                    .delete("/poll/options/" + optionId)
                    .then()
                    .statusCode(200);

            assertFalse(pollOptionRepository.findById(optionId).isPresent());
            optionId = -1L;
        } finally {
            deleteOptionQuietly(token, optionId);
            deletePollQuietly(token, pollId);
            deleteGroupQuietly(token, groupId);
        }
    }

    // Test Origin: AI-Assisted (Tool: Gemini 3.8 Flash on Antigravity)
    @Test
    void whenCastingSwitchingAndRemovingVotes_thenOptionVotesUpdateAccordingly() throws JSONException {
        String voterA = uniqueName("voterA");
        String voterB = uniqueName("voterB");
        String tokenA = jwtHelper.obtainJwt(voterA);
        String tokenB = jwtHelper.obtainJwt(voterB);

        String inviteCode = "PLL-VT-" + RUN_ID + "-" + SEQ.getAndIncrement();
        long groupId = createGroup(tokenA, uniqueName("Vote Group"), inviteCode);
        long pollId = createPoll(tokenA, groupId, uniqueName("Dinner spot"), "Evening meal");
        long option1 = createOption(tokenA, pollId, "Basecamp Grill");
        long option2 = createOption(tokenA, pollId, "Alpine Bakery");

        try {
            given()
                    .header("Authorization", "Bearer " + tokenB)
                    .when()
                    .patch("/group/join/" + inviteCode)
                    .then()
                    .statusCode(200);

            given()
                    .header("Authorization", "Bearer " + tokenA)
                    .when()
                    .post("/poll/options/" + option1 + "/vote")
                    .then()
                    .statusCode(200);

            given()
                    .header("Authorization", "Bearer " + tokenB)
                    .when()
                    .post("/poll/options/" + option1 + "/vote")
                    .then()
                    .statusCode(200);

            Response votesOpt1 = given()
                    .header("Authorization", "Bearer " + tokenA)
                    .when()
                    .get("/poll/options/" + option1 + "/votes");
            votesOpt1.then().statusCode(200);
            JSONArray opt1Votes = new JSONObject(votesOpt1.getBody().asString()).getJSONArray("data");
            assertEquals(2, opt1Votes.length());

            // Voter B switches vote from option1 to option2
            given()
                    .header("Authorization", "Bearer " + tokenB)
                    .when()
                    .post("/poll/options/" + option2 + "/vote")
                    .then()
                    .statusCode(200);

            Response opt1AfterSwitch = given()
                    .header("Authorization", "Bearer " + tokenA)
                    .when()
                    .get("/poll/options/" + option1 + "/votes");
            opt1AfterSwitch.then().statusCode(200);
            assertEquals(1, new JSONObject(opt1AfterSwitch.getBody().asString()).getJSONArray("data").length());

            Response opt2AfterSwitch = given()
                    .header("Authorization", "Bearer " + tokenA)
                    .when()
                    .get("/poll/options/" + option2 + "/votes");
            opt2AfterSwitch.then().statusCode(200);
            JSONArray opt2Votes = new JSONObject(opt2AfterSwitch.getBody().asString()).getJSONArray("data");
            assertEquals(1, opt2Votes.length());
            assertEquals(voterB, opt2Votes.getJSONObject(0).getString("voterUsername"));

            // Voter B removes their vote on the poll
            given()
                    .header("Authorization", "Bearer " + tokenB)
                    .when()
                    .delete("/poll/" + pollId + "/vote")
                    .then()
                    .statusCode(200);

            Response opt2AfterRemove = given()
                    .header("Authorization", "Bearer " + tokenA)
                    .when()
                    .get("/poll/options/" + option2 + "/votes");
            opt2AfterRemove.then().statusCode(200);
            assertEquals(0, new JSONObject(opt2AfterRemove.getBody().asString()).getJSONArray("data").length());
        } finally {
            deletePollQuietly(tokenA, pollId);
            deleteGroupQuietly(tokenA, groupId);
        }
    }

    // Test Origin: AI-Assisted (Tool: Gemini 3.8 Flash on Antigravity)
    @Test
    void whenOperatingOnMissingPollOptionGroupOrVote_thenReturnsNotFound() throws JSONException {
        String user = uniqueName("pollNotFoundUser");
        String token = jwtHelper.obtainJwt(user);
        long missingId = 999_999_999L;

        given()
                .header("Authorization", "Bearer " + token)
                .when()
                .get("/poll/" + missingId)
                .then()
                .statusCode(404);

        given()
                .header("Authorization", "Bearer " + token)
                .when()
                .get("/poll/group/" + missingId)
                .then()
                .statusCode(404);

        CreatePollRequest createReq = new CreatePollRequest();
        createReq.setQuestion("Orphan poll");
        createReq.setDescription("Orphan description");
        given()
                .header("Authorization", "Bearer " + token)
                .contentType(ContentType.JSON)
                .body(createReq)
                .when()
                .post("/poll/group/" + missingId)
                .then()
                .statusCode(404);

        UpdatePollRequest updateReq = new UpdatePollRequest();
        updateReq.setQuestion("Updated missing poll");
        updateReq.setDescription("Updated description");
        given()
                .header("Authorization", "Bearer " + token)
                .contentType(ContentType.JSON)
                .body(updateReq)
                .when()
                .put("/poll/" + missingId)
                .then()
                .statusCode(404);

        given()
                .header("Authorization", "Bearer " + token)
                .when()
                .delete("/poll/" + missingId)
                .then()
                .statusCode(404);

        given()
                .header("Authorization", "Bearer " + token)
                .queryParam("optionText", "Missing option")
                .when()
                .post("/poll/" + missingId + "/options")
                .then()
                .statusCode(404);

        given()
                .header("Authorization", "Bearer " + token)
                .when()
                .get("/poll/" + missingId + "/options")
                .then()
                .statusCode(404);

        given()
                .header("Authorization", "Bearer " + token)
                .queryParam("newOptionText", "Renamed missing option")
                .when()
                .put("/poll/options/" + missingId)
                .then()
                .statusCode(404);

        given()
                .header("Authorization", "Bearer " + token)
                .when()
                .delete("/poll/options/" + missingId)
                .then()
                .statusCode(404);

        given()
                .header("Authorization", "Bearer " + token)
                .when()
                .post("/poll/options/" + missingId + "/vote")
                .then()
                .statusCode(404);

        given()
                .header("Authorization", "Bearer " + token)
                .when()
                .get("/poll/options/" + missingId + "/votes")
                .then()
                .statusCode(404);

        given()
                .header("Authorization", "Bearer " + token)
                .when()
                .delete("/poll/" + missingId + "/vote")
                .then()
                .statusCode(404);
    }

    private String uniqueName(String prefix) {
        return prefix + "_" + RUN_ID + "_" + SEQ.getAndIncrement();
    }

    private long createGroup(String token, String groupName, String inviteCode) throws JSONException {
        CreateTripGroupRequest req = new CreateTripGroupRequest();
        req.setGroupName(groupName);
        req.setNumOfMembers(1);
        req.setMaxMembers(10);
        req.setStatus("planning");
        req.setPrivate(false);
        req.setInviteCode(inviteCode);

        Response res = given()
                .header("Authorization", "Bearer " + token)
                .contentType(ContentType.JSON)
                .body(req)
                .when()
                .post("/group");

        res.then().statusCode(200);
        return new JSONObject(res.getBody().asString()).getLong("data");
    }

    private long createPoll(String token, long groupId, String question, String description) throws JSONException {
        CreatePollRequest req = new CreatePollRequest();
        req.setQuestion(question);
        req.setDescription(description);

        Response res = given()
                .header("Authorization", "Bearer " + token)
                .contentType(ContentType.JSON)
                .body(req)
                .when()
                .post("/poll/group/" + groupId);

        res.then().statusCode(200);
        return new JSONObject(res.getBody().asString()).getLong("data");
    }

    private long createOption(String token, long pollId, String optionText) throws JSONException {
        Response res = given()
                .header("Authorization", "Bearer " + token)
                .queryParam("optionText", optionText)
                .when()
                .post("/poll/" + pollId + "/options");

        res.then().statusCode(200);
        return new JSONObject(res.getBody().asString()).getLong("data");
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

    private void deleteOptionQuietly(String token, long optionId) {
        if (optionId > 0) {
            given()
                    .header("Authorization", "Bearer " + token)
                    .when()
                    .delete("/poll/options/" + optionId);
        }
    }

    private void deletePollQuietly(String token, long pollId) {
        if (pollId > 0) {
            given()
                    .header("Authorization", "Bearer " + token)
                    .when()
                    .delete("/poll/" + pollId);
        }
    }

    private void deleteGroupQuietly(String token, long groupId) {
        if (groupId > 0 && tripGroupRepository.existsById(groupId)) {
            given()
                    .header("Authorization", "Bearer " + token)
                    .when()
                    .delete("/group/" + groupId);
        }
    }
}