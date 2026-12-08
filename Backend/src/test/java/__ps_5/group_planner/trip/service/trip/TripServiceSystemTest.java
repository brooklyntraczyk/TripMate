package __ps_5.group_planner.trip.service.trip;

import __ps_5.group_planner.account.repository.AccountRepository;
import __ps_5.group_planner.group.request.CreateTripGroupRequest;
import __ps_5.group_planner.trip.request.CreateTripRequest;
import __ps_5.group_planner.trip.request.UpdateTripRequest;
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
public class TripServiceSystemTest {

    private static final AtomicInteger SEQ = new AtomicInteger(1);
    private static final String RUN_ID = UUID.randomUUID().toString().substring(0, 8);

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
    void whenOwnerCreatesReadsUpdatesAndDeletesTripViaApi_thenResponsesReflectStateChanges() throws JSONException {
        String owner = uniqueName("raTripOwner");
        String token = jwtHelper.obtainJwt(owner);
        long groupId = createGroup(token, uniqueName("RA Group"), "TR-RA-" + RUN_ID + "-" + SEQ.getAndIncrement());

        String initialName = uniqueName("North Cascades Loop");
        String initialLocation = "Marblemount, WA";
        long tripId = createTrip(token, groupId, initialName, initialLocation, false);

        try {
            given()
                    .header("Authorization", "Bearer " + token)
                    .when()
                    .get("/trip/" + tripId)
                    .then()
                    .statusCode(200)
                    .body("data.id", equalTo((int) tripId))
                    .body("data.tripName", equalTo(initialName))
                    .body("data.location", equalTo(initialLocation));

            Response allResp = given()
                    .header("Authorization", "Bearer " + token)
                    .when()
                    .get("/trip/all");
            allResp.then().statusCode(200);
            assertNotNull(findById(new JSONObject(allResp.getBody().asString()).getJSONArray("data"), tripId));

            String updatedName = uniqueName("North Cascades Extended");
            String updatedLocation = "Stehekin, WA";
            UpdateTripRequest updateReq = new UpdateTripRequest();
            updateReq.setTripName(updatedName);
            updateReq.setLocation(updatedLocation);

            given()
                    .header("Authorization", "Bearer " + token)
                    .contentType(ContentType.JSON)
                    .body(updateReq)
                    .when()
                    .put("/trip/" + tripId)
                    .then()
                    .statusCode(200);

            given()
                    .header("Authorization", "Bearer " + token)
                    .when()
                    .get("/trip/" + tripId)
                    .then()
                    .statusCode(200)
                    .body("data.tripName", equalTo(updatedName))
                    .body("data.location", equalTo(updatedLocation));

            given()
                    .header("Authorization", "Bearer " + token)
                    .when()
                    .delete("/trip/" + tripId)
                    .then()
                    .statusCode(200);

            given()
                    .header("Authorization", "Bearer " + token)
                    .when()
                    .get("/trip/" + tripId)
                    .then()
                    .statusCode(404);

            tripId = -1L;
        } finally {
            deleteTripQuietly(token, tripId);
            deleteGroupQuietly(token, groupId);
        }
    }

    // Test Origin: AI-Assisted (Tool: Gemini 3.8 Flash on Antigravity)
    @Test
    void whenQueryingPublicAndFeaturedTripsViaApi_thenReturnsExpectedVisibilityLists() throws JSONException {
        String owner = uniqueName("raVisOwner");
        String token = jwtHelper.obtainJwt(owner);
        long groupId = createGroup(token, uniqueName("RA Vis Group"), "TR-VS-" + RUN_ID + "-" + SEQ.getAndIncrement());

        long publicTripId = createTrip(token, groupId, uniqueName("Public Basin"), "Moab, UT", false);
        long privateTripId = createTrip(token, groupId, uniqueName("Private Cabin"), "Telluride, CO", true);

        try {
            Response publicResp = given()
                    .header("Authorization", "Bearer " + token)
                    .when()
                    .get("/trip/all-public");
            publicResp.then().statusCode(200);
            JSONArray publicArray = new JSONObject(publicResp.getBody().asString()).getJSONArray("data");
            assertNotNull(findById(publicArray, publicTripId));
            assertNull(findById(publicArray, privateTripId));

            Response featuredResp = given()
                    .header("Authorization", "Bearer " + token)
                    .when()
                    .get("/trip/all-featured");
            featuredResp.then().statusCode(200);
        } finally {
            deleteTripQuietly(token, privateTripId);
            deleteTripQuietly(token, publicTripId);
            deleteGroupQuietly(token, groupId);
        }
    }

    // Test Origin: AI-Assisted (Tool: Gemini 3.8 Flash on Antigravity)
    @Test
    void whenJoinedMemberOrStrangerAttemptsModifyOrDelete_thenReturnsForbidden() throws JSONException {
        String owner = uniqueName("raOwner");
        String member = uniqueName("raMember");
        String ownerToken = jwtHelper.obtainJwt(owner);
        String memberToken = jwtHelper.obtainJwt(member);

        String inviteCode = "TR-FB-" + RUN_ID + "-" + SEQ.getAndIncrement();
        long groupId = createGroup(ownerToken, uniqueName("RA Auth Group"), inviteCode);
        String originalName = uniqueName("Guarded Summit");
        String originalLocation = "Bozeman, MT";
        long tripId = createTrip(ownerToken, groupId, originalName, originalLocation, false);

        try {
            given()
                    .header("Authorization", "Bearer " + memberToken)
                    .when()
                    .patch("/group/join/" + inviteCode)
                    .then()
                    .statusCode(200);

            UpdateTripRequest updateReq = new UpdateTripRequest();
            updateReq.setTripName("Unauthorized Change");
            updateReq.setLocation("Nowhere");

            given()
                    .header("Authorization", "Bearer " + memberToken)
                    .contentType(ContentType.JSON)
                    .body(updateReq)
                    .when()
                    .put("/trip/" + tripId)
                    .then()
                    .statusCode(403);

            given()
                    .header("Authorization", "Bearer " + memberToken)
                    .when()
                    .delete("/trip/" + tripId)
                    .then()
                    .statusCode(403);

            given()
                    .header("Authorization", "Bearer " + ownerToken)
                    .when()
                    .get("/trip/" + tripId)
                    .then()
                    .statusCode(200)
                    .body("data.tripName", equalTo(originalName))
                    .body("data.location", equalTo(originalLocation));
        } finally {
            deleteTripQuietly(ownerToken, tripId);
            deleteGroupQuietly(ownerToken, groupId);
        }
    }

    // Test Origin: AI-Assisted (Tool: Gemini 3.8 Flash on Antigravity)
    @Test
    void whenTripIdDoesNotExist_thenEndpointsReturnNotFound() throws JSONException {
        String user = uniqueName("raMissing");
        String token = jwtHelper.obtainJwt(user);
        long missingId = 999_999_999L;

        given()
                .header("Authorization", "Bearer " + token)
                .when()
                .get("/trip/" + missingId)
                .then()
                .statusCode(404);

        UpdateTripRequest updateReq = new UpdateTripRequest();
        updateReq.setTripName("Missing");
        updateReq.setLocation("Nowhere");

        given()
                .header("Authorization", "Bearer " + token)
                .contentType(ContentType.JSON)
                .body(updateReq)
                .when()
                .put("/trip/" + missingId)
                .then()
                .statusCode(404);

        given()
                .header("Authorization", "Bearer " + token)
                .when()
                .delete("/trip/" + missingId)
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

    private long createTrip(String token, long groupId, String tripName, String location, boolean isPrivate) throws JSONException {
        String startDate = LocalDate.now().plusMonths(6).toString();
        String endDate = LocalDate.now().plusMonths(6).plusDays(4).toString();

        CreateTripRequest req = new CreateTripRequest();
        req.setTripName(tripName);
        req.setLocation(location);
        req.setDates(List.of(startDate, endDate));
        req.setMaxPeople("6");
        req.setDescription("RestAssured trip test");
        req.setIsPrivate(String.valueOf(isPrivate));
        req.setActivities(List.of("Hiking"));

        Response res = given()
                .header("Authorization", "Bearer " + token)
                .contentType(ContentType.JSON)
                .body(req)
                .when()
                .post("/group/" + groupId + "/trip");

        res.then().statusCode(200);
        return new JSONObject(res.getBody().asString()).getLong("data");
    }

    private JSONObject findById(JSONArray array, long targetId) throws JSONException {
        for (int i = 0; i < array.length(); i++) {
            JSONObject obj = array.getJSONObject(i);
            if (obj.optLong("id", -1L) == targetId) {
                return obj;
            }
        }
        return null;
    }

    private void deleteTripQuietly(String token, long tripId) {
        if (tripId > 0) {
            given()
                    .header("Authorization", "Bearer " + token)
                    .when()
                    .delete("/trip/" + tripId);
        }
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