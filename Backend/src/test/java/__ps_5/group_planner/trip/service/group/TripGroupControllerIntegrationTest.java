package __ps_5.group_planner.trip.service.group;

import __ps_5.group_planner.account.repository.AccountRepository;
import __ps_5.group_planner.group.repository.TripGroupRepository;
import __ps_5.group_planner.group.request.CreateTripGroupRequest;
import __ps_5.group_planner.group.request.UpdateTripGroupRequest;
import __ps_5.group_planner.trip.request.CreateTripRequest;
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

import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import static io.restassured.RestAssured.given;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class TripGroupControllerIntegrationTest {

    private static final AtomicInteger SEQ = new AtomicInteger(1);

    @Autowired
    private AccountRepository accountRepository;

    @Autowired
    private TripGroupRepository tripGroupRepository;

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
    void whenOwnerCreatesUpdatesAndDeletesGroup_thenLifecyclePersistsAndCleansUp() throws JSONException {
        String owner = uniqueName("grpOwner");
        String token = jwtHelper.obtainJwt(owner);
        String inviteCode = "GRP-" + SEQ.getAndIncrement();

        long groupId = createGroup(token, "Cascades Crew", inviteCode);

        try {
            Response getResp = given()
                    .header("Authorization", "Bearer " + token)
                    .when()
                    .get("/group/" + groupId);

            assertEquals(200, getResp.getStatusCode(), getResp.getBody().asString());
            JSONObject data = new JSONObject(getResp.getBody().asString()).getJSONObject("data");
            assertEquals("Cascades Crew", data.getString("groupName"));

            UpdateTripGroupRequest updateReq = new UpdateTripGroupRequest();
            updateReq.setGroupName("Cascades Crew Updated");

            Response updateResp = given()
                    .header("Authorization", "Bearer " + token)
                    .contentType(ContentType.JSON)
                    .body(updateReq)
                    .when()
                    .put("/group/" + groupId);

            assertEquals(200, updateResp.getStatusCode(), updateResp.getBody().asString());

            JSONObject afterUpdate = new JSONObject(
                    given().header("Authorization", "Bearer " + token).when().get("/group/" + groupId).getBody().asString()
            ).getJSONObject("data");
            assertEquals("Cascades Crew Updated", afterUpdate.getString("groupName"));

            Response deleteResp = given()
                    .header("Authorization", "Bearer " + token)
                    .when()
                    .delete("/group/" + groupId);

            assertEquals(200, deleteResp.getStatusCode(), deleteResp.getBody().asString());
            assertFalse(tripGroupRepository.findById(groupId).isPresent());
        } finally {
            deleteGroupQuietly(token, groupId);
        }
    }

    // Test Origin: AI-Assisted (Tool: Gemini 3.8 Flash on Antigravity)
    @Test
    void whenUserJoinsAndOwnerRemovesMember_thenGroupAccountsAndMyGroupsUpdate() throws JSONException {
        String owner = uniqueName("joinOwner");
        String member = uniqueName("joinMember");
        String ownerToken = jwtHelper.obtainJwt(owner);
        String memberToken = jwtHelper.obtainJwt(member);
        String inviteCode = "JOIN-" + SEQ.getAndIncrement();

        long groupId = createGroup(ownerToken, "Rocky Mountain Loop", inviteCode);

        try {
            given()
                    .header("Authorization", "Bearer " + memberToken)
                    .when()
                    .patch("/group/join/" + inviteCode)
                    .then()
                    .statusCode(200);

            Response accountsResp = given()
                    .header("Authorization", "Bearer " + ownerToken)
                    .when()
                    .get("/group/" + groupId + "/accounts");

            assertEquals(200, accountsResp.getStatusCode());
            JSONArray members = new JSONObject(accountsResp.getBody().asString()).getJSONArray("data");
            assertEquals(2, members.length());

            Response myGroupsResp = given()
                    .header("Authorization", "Bearer " + memberToken)
                    .when()
                    .get("/group/my-groups");

            assertEquals(200, myGroupsResp.getStatusCode());
            JSONArray myGroups = new JSONObject(myGroupsResp.getBody().asString()).getJSONArray("data");
            assertTrue(containsId(myGroups, groupId));

            given()
                    .header("Authorization", "Bearer " + ownerToken)
                    .when()
                    .patch("/group/" + groupId + "/remove/" + member)
                    .then()
                    .statusCode(200);

            JSONArray remaining = new JSONObject(
                    given().header("Authorization", "Bearer " + ownerToken)
                            .when().get("/group/" + groupId + "/accounts").getBody().asString()
            ).getJSONArray("data");
            assertEquals(1, remaining.length());
            assertEquals(owner, remaining.getJSONObject(0).getString("username"));
        } finally {
            deleteGroupQuietly(ownerToken, groupId);
        }
    }

    // Test Origin: AI-Assisted (Tool: Gemini 3.8 Flash on Antigravity)
    @Test
    void whenNonOwnerMutatesGroupOrCreatesTrip_thenForbiddenIsReturned() throws JSONException {
        String owner = uniqueName("secOwner");
        String outsider = uniqueName("secOutsider");
        String ownerToken = jwtHelper.obtainJwt(owner);
        String outsiderToken = jwtHelper.obtainJwt(outsider);
        String inviteCode = "SEC-" + SEQ.getAndIncrement();

        long groupId = createGroup(ownerToken, "Private Expedition", inviteCode);

        try {
            UpdateTripGroupRequest updateReq = new UpdateTripGroupRequest();
            updateReq.setGroupName("Hijacked Name");

            given()
                    .header("Authorization", "Bearer " + outsiderToken)
                    .contentType(ContentType.JSON)
                    .body(updateReq)
                    .when()
                    .put("/group/" + groupId)
                    .then()
                    .statusCode(403);

            CreateTripRequest tripReq = buildTripRequest("Unauthorized Trip");
            given()
                    .header("Authorization", "Bearer " + outsiderToken)
                    .contentType(ContentType.JSON)
                    .body(tripReq)
                    .when()
                    .post("/group/" + groupId + "/trip")
                    .then()
                    .statusCode(403);

            given()
                    .header("Authorization", "Bearer " + outsiderToken)
                    .when()
                    .delete("/group/" + groupId)
                    .then()
                    .statusCode(403);

            assertTrue(tripGroupRepository.findById(groupId).isPresent());
        } finally {
            deleteGroupQuietly(ownerToken, groupId);
        }
    }

    // Test Origin: AI-Assisted (Tool: Gemini 3.8 Flash on Antigravity)
    @Test
    void whenOwnerCreatesTripForGroup_thenTripAppearsInGroupTrips() throws JSONException {
        String owner = uniqueName("tripGrpOwner");
        String ownerToken = jwtHelper.obtainJwt(owner);
        String inviteCode = "TRP-" + SEQ.getAndIncrement();

        long groupId = createGroup(ownerToken, "Olympic Peninsula", inviteCode);

        try {
            Response createTripResp = given()
                    .header("Authorization", "Bearer " + ownerToken)
                    .contentType(ContentType.JSON)
                    .body(buildTripRequest("Hoh River Trail"))
                    .when()
                    .post("/group/" + groupId + "/trip");

            assertEquals(200, createTripResp.getStatusCode(), createTripResp.getBody().asString());
            long tripId = new JSONObject(createTripResp.getBody().asString()).getLong("data");
            assertTrue(tripId > 0);

            Response tripsResp = given()
                    .header("Authorization", "Bearer " + ownerToken)
                    .when()
                    .get("/group/" + groupId + "/trips");

            assertEquals(200, tripsResp.getStatusCode());
            JSONArray trips = new JSONObject(tripsResp.getBody().asString()).getJSONArray("data");
            assertTrue(containsId(trips, tripId));
        } finally {
            deleteGroupQuietly(ownerToken, groupId);
        }
    }

    // Test Origin: AI-Assisted (Tool: Gemini 3.8 Flash on Antigravity)
    @Test
    void whenDuplicateInviteCodeOrMissingGroupId_thenReturnsExpectedErrorStatus() throws JSONException {
        String owner = uniqueName("errOwner");
        String user = uniqueName("errUser");
        String ownerToken = jwtHelper.obtainJwt(owner);
        String userToken = jwtHelper.obtainJwt(user);
        String inviteCode = "DUP-" + SEQ.getAndIncrement();

        long groupId = createGroup(ownerToken, "First Group", inviteCode);

        try {
            CreateTripGroupRequest duplicateReq = new CreateTripGroupRequest();
            duplicateReq.setGroupName("Second Group");
            duplicateReq.setNumOfMembers(1);
            duplicateReq.setMaxMembers(8);
            duplicateReq.setStatus("planning");
            duplicateReq.setPrivate(false);
            duplicateReq.setInviteCode(inviteCode);

            Response dupResp = given()
                    .header("Authorization", "Bearer " + ownerToken)
                    .contentType(ContentType.JSON)
                    .body(duplicateReq)
                    .when()
                    .post("/group");

            assertTrue(dupResp.getStatusCode() >= 400);

            given()
                    .header("Authorization", "Bearer " + userToken)
                    .when()
                    .patch("/group/join/NONEXISTENT-CODE-999")
                    .then()
                    .statusCode(404);

            given()
                    .header("Authorization", "Bearer " + ownerToken)
                    .when()
                    .get("/group/999999999")
                    .then()
                    .statusCode(404);
        } finally {
            deleteGroupQuietly(ownerToken, groupId);
        }
    }

    private String uniqueName(String prefix) {
        return prefix + "_" + SEQ.getAndIncrement();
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

        assertEquals(200, res.getStatusCode(), res.getBody().asString());
        return new JSONObject(res.getBody().asString()).getLong("data");
    }

    private CreateTripRequest buildTripRequest(String tripName) {
        CreateTripRequest req = new CreateTripRequest();
        req.setTripName(tripName);
        req.setLocation("Forks, WA");
        req.setDates(List.of("2027-08-01", "2027-08-04"));
        req.setMaxPeople("6");
        req.setDescription("Rainforest trek");
        req.setIsPrivate("false");
        req.setActivities(List.of("Hiking"));
        return req;
    }

    private boolean containsId(JSONArray array, long targetId) throws JSONException {
        for (int i = 0; i < array.length(); i++) {
            if (array.getJSONObject(i).optLong("id", -1L) == targetId) {
                return true;
            }
        }
        return false;
    }

    private void deleteGroupQuietly(String token, long groupId) {
        if (groupId > 0) {
            given()
                    .header("Authorization", "Bearer " + token)
                    .when()
                    .delete("/group/" + groupId);
        }
    }
}