package __ps_5.group_planner.trip.service.admin;

import __ps_5.group_planner.account.enums.AccountStatus;
import __ps_5.group_planner.account.enums.Role;
import __ps_5.group_planner.account.repository.AccountRepository;
import __ps_5.group_planner.admin.request.CreateReportRequest;
import __ps_5.group_planner.admin.request.UpdateRoleRequest;
import __ps_5.group_planner.admin.request.UpdateStatusRequest;
import __ps_5.group_planner.group.repository.TripGroupRepository;
import __ps_5.group_planner.group.request.CreateTripGroupRequest;
import __ps_5.group_planner.trip.repository.TripRepository;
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
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class AdminControllerSystemTest {

    private static final AtomicInteger SEQ = new AtomicInteger(1);
    private static final String RUN_ID = UUID.randomUUID().toString().substring(0, 8);

    @Autowired
    private AccountRepository accountRepository;

    @Autowired
    private TripGroupRepository tripGroupRepository;

    @Autowired
    private TripRepository tripRepository;

    @LocalServerPort
    private int port;

    private JwtTestHelper jwtHelper;

    @BeforeEach
    void setUp() {
        RestAssured.baseURI = "http://localhost";
        RestAssured.port = port;
        jwtHelper = new JwtTestHelper(accountRepository);
    }

    // Test Origin: AI-Assisted (Tool: Claude Sonnet 5.5 on Claude Code)
    @Test
    void whenAdminListsAndFetchesUsers_thenUsersAreReturnedAndUnknownIdIsNotFound() throws JSONException {
        String adminToken = jwtHelper.obtainJwtWithRole(uniqueName("admList"), Role.ADMIN);
        String userName = uniqueName("admUser");
        jwtHelper.obtainJwtWithRole(userName, Role.USER);
        long userId = accountRepository.findByUsername(userName).orElseThrow().getId();

        given()
                .header("Authorization", "Bearer " + adminToken)
                .when()
                .get("/admin/users/" + userId)
                .then()
                .statusCode(200)
                .body("data.username", equalTo(userName))
                .body("data.role", equalTo("TRAVELER"))
                .body("data.status", equalTo("ACTIVE"));

        Response listResp = given()
                .header("Authorization", "Bearer " + adminToken)
                .when()
                .get("/admin/users");
        listResp.then().statusCode(200);
        JSONObject listed = findObjectById(new JSONObject(listResp.getBody().asString()).getJSONArray("data"), userId);
        assertNotNull(listed);
        assertEquals(userName, listed.getString("username"));

        given()
                .header("Authorization", "Bearer " + adminToken)
                .when()
                .get("/admin/users/999999999")
                .then()
                .statusCode(404)
                .body("message", containsString("was not found"));
    }

    // Test Origin: AI-Assisted (Tool: Claude Sonnet 5.5 on Claude Code)
    @Test
    void whenAdminChangesRoleAndStatus_thenChangesPersistAndInvalidInputIsRejected() throws JSONException {
        String adminToken = jwtHelper.obtainJwtWithRole(uniqueName("admRole"), Role.ADMIN);
        String userName = uniqueName("admTarget");
        jwtHelper.obtainJwtWithRole(userName, Role.USER);
        long userId = accountRepository.findByUsername(userName).orElseThrow().getId();

        UpdateRoleRequest roleReq = new UpdateRoleRequest();
        roleReq.setRole(Role.GUIDE);
        given()
                .header("Authorization", "Bearer " + adminToken)
                .contentType(ContentType.JSON)
                .body(roleReq)
                .when()
                .patch("/admin/users/" + userId + "/role")
                .then()
                .statusCode(200)
                .body("message", equalTo("Role successfully updated"));
        assertEquals(Role.GUIDE, accountRepository.findById(userId).orElseThrow().getRole());

        UpdateStatusRequest statusReq = new UpdateStatusRequest();
        statusReq.setStatus(AccountStatus.SUSPENDED);
        given()
                .header("Authorization", "Bearer " + adminToken)
                .contentType(ContentType.JSON)
                .body(statusReq)
                .when()
                .patch("/admin/users/" + userId + "/status")
                .then()
                .statusCode(200)
                .body("message", equalTo("Status successfully updated"));
        assertEquals(AccountStatus.SUSPENDED, accountRepository.findById(userId).orElseThrow().getStatus());

        given()
                .header("Authorization", "Bearer " + adminToken)
                .when()
                .get("/admin/users/" + userId)
                .then()
                .statusCode(200)
                .body("data.role", equalTo("GUIDE"))
                .body("data.status", equalTo("SUSPENDED"));

        statusReq.setStatus(AccountStatus.ACTIVE);
        given()
                .header("Authorization", "Bearer " + adminToken)
                .contentType(ContentType.JSON)
                .body(statusReq)
                .when()
                .patch("/admin/users/" + userId + "/status")
                .then()
                .statusCode(200);
        assertEquals(AccountStatus.ACTIVE, accountRepository.findById(userId).orElseThrow().getStatus());

        // an unknown role value, a missing role and unknown users are rejected
        given()
                .header("Authorization", "Bearer " + adminToken)
                .contentType(ContentType.JSON)
                .body(Map.of("role", "NOT_A_ROLE"))
                .when()
                .patch("/admin/users/" + userId + "/role")
                .then()
                .statusCode(400);
        given()
                .header("Authorization", "Bearer " + adminToken)
                .contentType(ContentType.JSON)
                .body(Map.of())
                .when()
                .patch("/admin/users/" + userId + "/status")
                .then()
                .statusCode(400);
        given()
                .header("Authorization", "Bearer " + adminToken)
                .contentType(ContentType.JSON)
                .body(roleReq)
                .when()
                .patch("/admin/users/999999999/role")
                .then()
                .statusCode(404);
        assertEquals(Role.GUIDE, accountRepository.findById(userId).orElseThrow().getRole());
    }

    // Test Origin: AI-Assisted (Tool: Claude Sonnet 5.5 on Claude Code)
    @Test
    void whenAdminManagesReports_thenReportsAreListedNewestFirstAndCanBeDeleted() throws JSONException, InterruptedException {
        String adminName = uniqueName("admReport");
        String adminToken = jwtHelper.obtainJwtWithRole(adminName, Role.ADMIN);

        long firstId = createReport(adminToken, uniqueName("First report"), "older report");
        Thread.sleep(50);
        long secondId = createReport(adminToken, uniqueName("Second report"), "newer report");

        Response listResp = given()
                .header("Authorization", "Bearer " + adminToken)
                .when()
                .get("/admin/reports");
        listResp.then().statusCode(200);
        JSONArray reports = new JSONObject(listResp.getBody().asString()).getJSONArray("data");
        int firstIndex = indexOfId(reports, firstId);
        int secondIndex = indexOfId(reports, secondId);
        assertTrue(firstIndex >= 0 && secondIndex >= 0);
        assertTrue(secondIndex < firstIndex, "newest report must come first");
        assertEquals(adminName, reports.getJSONObject(firstIndex).getString("authorUsername"));

        given()
                .header("Authorization", "Bearer " + adminToken)
                .when()
                .delete("/admin/reports/" + firstId)
                .then()
                .statusCode(200)
                .body("message", equalTo("Report successfully deleted"));

        Response afterResp = given()
                .header("Authorization", "Bearer " + adminToken)
                .when()
                .get("/admin/reports");
        JSONArray after = new JSONObject(afterResp.getBody().asString()).getJSONArray("data");
        assertEquals(-1, indexOfId(after, firstId));
        assertTrue(indexOfId(after, secondId) >= 0);

        given()
                .header("Authorization", "Bearer " + adminToken)
                .when()
                .delete("/admin/reports/" + firstId)
                .then()
                .statusCode(404);

        CreateReportRequest blankTitle = new CreateReportRequest();
        blankTitle.setTitle("   ");
        blankTitle.setMessage("no title");
        given()
                .header("Authorization", "Bearer " + adminToken)
                .contentType(ContentType.JSON)
                .body(blankTitle)
                .when()
                .post("/admin/reports")
                .then()
                .statusCode(400);

        CreateReportRequest longMessage = new CreateReportRequest();
        longMessage.setTitle("Too long");
        longMessage.setMessage("x".repeat(1001));
        given()
                .header("Authorization", "Bearer " + adminToken)
                .contentType(ContentType.JSON)
                .body(longMessage)
                .when()
                .post("/admin/reports")
                .then()
                .statusCode(400);

        deleteReportQuietly(adminToken, secondId);
    }

    // Test Origin: AI-Assisted (Tool: Claude Sonnet 5.5 on Claude Code)
    @Test
    void whenAdminDeletesTripsAndGroups_thenTheyAreRemovedFromTheDatabase() throws JSONException {
        String adminToken = jwtHelper.obtainJwtWithRole(uniqueName("admMod"), Role.ADMIN);
        String ownerToken = jwtHelper.obtainJwt(uniqueName("admModOwner"));

        long keptGroup = createGroup(ownerToken, uniqueName("Kept Group"), "ADM-KG-" + RUN_ID + "-" + SEQ.getAndIncrement());
        long keptTrip = createTrip(ownerToken, keptGroup);
        long doomedGroup = createGroup(ownerToken, uniqueName("Doomed Group"), "ADM-DG-" + RUN_ID + "-" + SEQ.getAndIncrement());
        long doomedTrip = createTrip(ownerToken, doomedGroup);

        try {
            Response groupsResp = given()
                    .header("Authorization", "Bearer " + adminToken)
                    .when()
                    .get("/admin/groups");
            groupsResp.then().statusCode(200);
            JSONArray groups = new JSONObject(groupsResp.getBody().asString()).getJSONArray("data");
            assertTrue(indexOfId(groups, keptGroup) >= 0);
            assertTrue(indexOfId(groups, doomedGroup) >= 0);

            Response tripsResp = given()
                    .header("Authorization", "Bearer " + adminToken)
                    .when()
                    .get("/admin/trips");
            tripsResp.then().statusCode(200);
            JSONArray trips = new JSONObject(tripsResp.getBody().asString()).getJSONArray("data");
            assertTrue(indexOfId(trips, keptTrip) >= 0);
            assertTrue(indexOfId(trips, doomedTrip) >= 0);

            // removing a trip leaves the other trip and the group alone
            given()
                    .header("Authorization", "Bearer " + adminToken)
                    .when()
                    .delete("/admin/trips/" + keptTrip)
                    .then()
                    .statusCode(200)
                    .body("message", equalTo("Trip successfully deleted"));
            assertFalse(tripRepository.findById(keptTrip).isPresent());
            assertTrue(tripRepository.findById(doomedTrip).isPresent());
            assertTrue(tripGroupRepository.existsById(keptGroup));

            // removing a group takes its trips with it
            given()
                    .header("Authorization", "Bearer " + adminToken)
                    .when()
                    .delete("/admin/groups/" + doomedGroup)
                    .then()
                    .statusCode(200)
                    .body("message", equalTo("Group successfully deleted"));
            assertFalse(tripGroupRepository.existsById(doomedGroup));
            assertFalse(tripRepository.findById(doomedTrip).isPresent());

            given()
                    .header("Authorization", "Bearer " + adminToken)
                    .when()
                    .delete("/admin/groups/" + doomedGroup)
                    .then()
                    .statusCode(404);
            given()
                    .header("Authorization", "Bearer " + adminToken)
                    .when()
                    .delete("/admin/trips/" + keptTrip)
                    .then()
                    .statusCode(404);
        } finally {
            deleteGroupQuietly(ownerToken, keptGroup);
            deleteGroupQuietly(ownerToken, doomedGroup);
        }
    }

    // Test Origin: AI-Assisted (Tool: Claude Sonnet 5.5 on Claude Code)
    @Test
    void whenAdminDeletesUsers_thenOwnerOfAGroupIsRefusedAndAnIdleUserIsRemoved() throws JSONException {
        String adminToken = jwtHelper.obtainJwtWithRole(uniqueName("admDel"), Role.ADMIN);

        String ownerName = uniqueName("admDelOwner");
        String ownerToken = jwtHelper.obtainJwt(ownerName);
        long ownerId = accountRepository.findByUsername(ownerName).orElseThrow().getId();
        long groupId = createGroup(ownerToken, uniqueName("Owned Group"), "ADM-OW-" + RUN_ID + "-" + SEQ.getAndIncrement());

        String idleName = uniqueName("admIdle");
        jwtHelper.obtainJwt(idleName);
        long idleId = accountRepository.findByUsername(idleName).orElseThrow().getId();

        try {
            given()
                    .header("Authorization", "Bearer " + adminToken)
                    .when()
                    .delete("/admin/users/" + ownerId)
                    .then()
                    .statusCode(409)
                    .body("message", containsString("Suspend the account instead"));
            assertTrue(accountRepository.findById(ownerId).isPresent());

            given()
                    .header("Authorization", "Bearer " + adminToken)
                    .when()
                    .delete("/admin/users/" + idleId)
                    .then()
                    .statusCode(200)
                    .body("message", equalTo("User successfully deleted"));
            assertFalse(accountRepository.findById(idleId).isPresent());

            given()
                    .header("Authorization", "Bearer " + adminToken)
                    .when()
                    .delete("/admin/users/" + idleId)
                    .then()
                    .statusCode(404);
        } finally {
            deleteGroupQuietly(ownerToken, groupId);
        }
    }

    // Test Origin: AI-Assisted (Tool: Claude Sonnet 5.5 on Claude Code)
    @Test
    void whenNonAdminOrAnonymousCallsAdminEndpoints_thenRequestIsRejected() throws JSONException {
        String adminToken = jwtHelper.obtainJwtWithRole(uniqueName("admSec"), Role.ADMIN);
        String userName = uniqueName("admSecUser");
        String userToken = jwtHelper.obtainJwtWithRole(userName, Role.USER);
        String guideToken = jwtHelper.obtainJwtWithRole(uniqueName("admSecGuide"), Role.GUIDE);
        long userId = accountRepository.findByUsername(userName).orElseThrow().getId();

        UpdateRoleRequest promote = new UpdateRoleRequest();
        promote.setRole(Role.ADMIN);
        CreateReportRequest report = new CreateReportRequest();
        report.setTitle("Sneaky");
        report.setMessage("not allowed");

        for (String token : List.of(userToken, guideToken)) {
            given().header("Authorization", "Bearer " + token)
                    .when().get("/admin/users").then().statusCode(403);
            given().header("Authorization", "Bearer " + token)
                    .when().get("/admin/reports").then().statusCode(403);
            given().header("Authorization", "Bearer " + token)
                    .when().get("/admin/trips").then().statusCode(403);
            given().header("Authorization", "Bearer " + token)
                    .when().get("/admin/groups").then().statusCode(403);
            given().header("Authorization", "Bearer " + token)
                    .contentType(ContentType.JSON).body(promote)
                    .when().patch("/admin/users/" + userId + "/role").then().statusCode(403);
            given().header("Authorization", "Bearer " + token)
                    .contentType(ContentType.JSON).body(report)
                    .when().post("/admin/reports").then().statusCode(403);
            given().header("Authorization", "Bearer " + token)
                    .when().delete("/admin/users/" + userId).then().statusCode(403);
        }

        given().when().get("/admin/users").then().statusCode(anyOf(is(401), is(403)));

        // the failed promotion changed nothing
        given()
                .header("Authorization", "Bearer " + adminToken)
                .when()
                .get("/admin/users/" + userId)
                .then()
                .statusCode(200)
                .body("data.role", equalTo("TRAVELER"));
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

    private long createTrip(String token, long groupId) throws JSONException {
        CreateTripRequest req = new CreateTripRequest();
        req.setLocation("Rome");
        req.setDates(List.of("12-05-2026", "12-06-2026"));
        req.setTripName(uniqueName("Rome trip"));
        req.setMaxPeople("10");
        req.setDescription("admin system test trip");
        req.setIsPrivate("false");
        req.setActivities(List.of());

        Response res = given()
                .header("Authorization", "Bearer " + token)
                .contentType(ContentType.JSON)
                .body(req)
                .when()
                .post("/group/" + groupId + "/trip");

        res.then().statusCode(200);
        return new JSONObject(res.getBody().asString()).getLong("data");
    }

    private long createReport(String adminToken, String title, String message) throws JSONException {
        CreateReportRequest req = new CreateReportRequest();
        req.setTitle(title);
        req.setMessage(message);

        Response res = given()
                .header("Authorization", "Bearer " + adminToken)
                .contentType(ContentType.JSON)
                .body(req)
                .when()
                .post("/admin/reports");

        res.then().statusCode(201);
        return new JSONObject(res.getBody().asString()).getJSONObject("data").getLong("id");
    }

    private int indexOfId(JSONArray array, long targetId) throws JSONException {
        for (int i = 0; i < array.length(); i++) {
            if (array.getJSONObject(i).optLong("id", -1L) == targetId) {
                return i;
            }
        }
        return -1;
    }

    private JSONObject findObjectById(JSONArray array, long targetId) throws JSONException {
        int index = indexOfId(array, targetId);
        return index < 0 ? null : array.getJSONObject(index);
    }

    private void deleteReportQuietly(String adminToken, long reportId) {
        if (reportId > 0) {
            given()
                    .header("Authorization", "Bearer " + adminToken)
                    .when()
                    .delete("/admin/reports/" + reportId);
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