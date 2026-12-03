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

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class TripGroupControllerSystemTest {

    private static final AtomicInteger SEQ = new AtomicInteger(1);
    private static final String RUN_ID = UUID.randomUUID().toString().substring(0, 8);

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
        String inviteCode = "GRP-" + RUN_ID + "-" + SEQ.getAndIncrement();

        long groupId = createGroup(token, "Cascades Crew", inviteCode);

        try {
            Response getResp = given()
                    .header("Authorization", "Bearer " + token)
                    .when()
                    .get("/group/" + groupId);

            getResp.then()
                    .statusCode(200)
                    .body("data.groupName", equalTo("Cascades Crew"));

            UpdateTripGroupRequest updateReq = new UpdateTripGroupRequest();
            updateReq.setGroupName("Cascades Crew Updated");

            given()
                    .header("Authorization", "Bearer " + token)
                    .contentType(ContentType.JSON)
                    .body(updateReq)
                    .when()
                    .put("/group/" + groupId)
                    .then()
                    .statusCode(200);

            given()
                    .header("Authorization", "Bearer " + token)
                    .when()
                    .get("/group/" + groupId)
                    .then()
                    .statusCode(200)
                    .body("data.groupName", equalTo("Cascades Crew Updated"));

            assertEquals("Cascades Crew Updated", tripGroupRepository.findById(groupId).orElseThrow().getGroupName());

            given()
                    .header("Authorization", "Bearer " + token)
                    .when()
                    .delete("/group/" + groupId)
                    .then()
                    .statusCode(200);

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
        String inviteCode = "JOIN-" + RUN_ID + "-" + SEQ.getAndIncrement();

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

            accountsResp.then().statusCode(200);
            JSONArray members = new JSONObject(accountsResp.getBody().asString()).getJSONArray("data");
            assertTrue(containsUsername(members, owner));
            assertTrue(containsUsername(members, member));

            Response myGroupsResp = given()
                    .header("Authorization", "Bearer " + memberToken)
                    .when()
                    .get("/group/my-groups");

            myGroupsResp.then().statusCode(200);
            assertTrue(containsId(new JSONObject(myGroupsResp.getBody().asString()).getJSONArray("data"), groupId));

            given()
                    .header("Authorization", "Bearer " + ownerToken)
                    .when()
                    .patch("/group/" + groupId + "/remove/" + member)
                    .then()
                    .statusCode(200);

            Response remainingResp = given()
                    .header("Authorization", "Bearer " + ownerToken)
                    .when()
                    .get("/group/" + groupId + "/accounts");
            remainingResp.then().statusCode(200);
            JSONArray remaining = new JSONObject(remainingResp.getBody().asString()).getJSONArray("data");
            assertTrue(containsUsername(remaining, owner));
            assertFalse(containsUsername(remaining, member));

            Response myGroupsAfterRemoval = given()
                    .header("Authorization", "Bearer " + memberToken)
                    .when()
                    .get("/group/my-groups");
            myGroupsAfterRemoval.then().statusCode(200);
            assertFalse(containsId(new JSONObject(myGroupsAfterRemoval.getBody().asString()).getJSONArray("data"), groupId));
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
        String inviteCode = "SEC-" + RUN_ID + "-" + SEQ.getAndIncrement();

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

            CreateTripRequest tripReq = buildTripRequest("Unauthorized Trip", "Forks, WA");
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
    void whenOwnerCreatesTripForGroup_thenTripAppearsInGroupTripsWithExpectedFields() throws JSONException {
        String owner = uniqueName("tripGrpOwner");
        String ownerToken = jwtHelper.obtainJwt(owner);
        String inviteCode = "TRP-" + RUN_ID + "-" + SEQ.getAndIncrement();

        long groupId = createGroup(ownerToken, "Olympic Peninsula", inviteCode);

        try {
            String tripName = "Hoh River Trail";
            String location = "Forks, WA";

            Response createTripResp = given()
                    .header("Authorization", "Bearer " + ownerToken)
                    .contentType(ContentType.JSON)
                    .body(buildTripRequest(tripName, location))
                    .when()
                    .post("/group/" + groupId + "/trip");

            createTripResp.then().statusCode(200);
            long tripId = new JSONObject(createTripResp.getBody().asString()).getLong("data");
            assertTrue(tripId > 0);

            Response tripsResp = given()
                    .header("Authorization", "Bearer " + ownerToken)
                    .when()
                    .get("/group/" + groupId + "/trips");

            tripsResp.then().statusCode(200);
            JSONObject createdTrip = findObjectById(
                    new JSONObject(tripsResp.getBody().asString()).getJSONArray("data"),
                    tripId
            );
            assertNotNull(createdTrip);
            assertEquals(tripName, createdTrip.getString("tripName"));
            assertEquals(location, createdTrip.getString("location"));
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
        String inviteCode = "DUP-" + RUN_ID + "-" + SEQ.getAndIncrement();

        long groupId = createGroup(ownerToken, "First Group", inviteCode);

        try {
            long countBefore = tripGroupRepository.count();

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

            dupResp.then().statusCode(500);
            assertEquals(countBefore, tripGroupRepository.count());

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

    private CreateTripRequest buildTripRequest(String tripName, String location) {
        String startDate = LocalDate.now().plusMonths(6).toString();
        String endDate = LocalDate.now().plusMonths(6).plusDays(3).toString();

        CreateTripRequest req = new CreateTripRequest();
        req.setTripName(tripName);
        req.setLocation(location);
        req.setDates(List.of(startDate, endDate));
        req.setMaxPeople("6");
        req.setDescription("Rainforest trek");
        req.setIsPrivate("false");
        req.setActivities(List.of("Hiking"));
        return req;
    }

    private boolean containsId(JSONArray array, long targetId) throws JSONException {
        return findObjectById(array, targetId) != null;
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

    private boolean containsUsername(JSONArray array, String username) throws JSONException {
        for (int i = 0; i < array.length(); i++) {
            if (username.equals(array.getJSONObject(i).optString("username", null))) {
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