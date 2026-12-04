package __ps_5.group_planner.trip.service.trip;

import __ps_5.group_planner.account.repository.AccountRepository;
import __ps_5.group_planner.group.request.CreateTripGroupRequest;
import __ps_5.group_planner.trip.repository.TripRepository;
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

    // Test Origin: AI-Assisted (Tool: Gemini 3.8 Flash on Antigravity)
    @Test
    void whenTripExists_thenGetTripByIdAndGetAllTripsReturnMappedDto() throws JSONException {
        String owner = uniqueName("svcTripReader");
        String token = jwtHelper.obtainJwt(owner);
        long groupId = createGroup(token, uniqueName("Read Group"), "TS-RD-" + RUN_ID + "-" + SEQ.getAndIncrement());
        String tripName = uniqueName("Sawtooth Traverse");
        String location = "Stanley, ID";
        long tripId = createTrip(token, groupId, tripName, location);

        try {
            Response byIdResp = given()
                    .header("Authorization", "Bearer " + token)
                    .when()
                    .get("/trip/" + tripId);

            byIdResp.then()
                    .statusCode(200)
                    .body("data.id", equalTo((int) tripId))
                    .body("data.tripName", equalTo(tripName))
                    .body("data.location", equalTo(location));

            Response allResp = given()
                    .header("Authorization", "Bearer " + token)
                    .when()
                    .get("/trip/all");

            allResp.then().statusCode(200);
            JSONObject listedTrip = findById(new JSONObject(allResp.getBody().asString()).getJSONArray("data"), tripId);
            assertNotNull(listedTrip);
            assertEquals(tripName, listedTrip.getString("tripName"));
            assertEquals(location, listedTrip.getString("location"));
        } finally {
            deleteTripQuietly(token, tripId);
            deleteGroupQuietly(token, groupId);
        }
    }

    // Test Origin: AI-Assisted (Tool: Gemini 3.8 Flash on Antigravity)
    @Test
    void whenGroupOwnerUpdatesTrip_thenChangesPersistInRepositoryAndDto() throws JSONException {
        String owner = uniqueName("svcTripUpdater");
        String token = jwtHelper.obtainJwt(owner);
        long groupId = createGroup(token, uniqueName("Update Group"), "TS-UP-" + RUN_ID + "-" + SEQ.getAndIncrement());
        long tripId = createTrip(token, groupId, uniqueName("Initial Ridge"), "Red Lodge, MT");

        try {
            String updatedName = uniqueName("Beartooth Summit");
            String updatedLocation = "Cooke City, MT";
            String updatedDescription = "High-alpine push";

            UpdateTripRequest updateReq = new UpdateTripRequest();
            updateReq.setTripName(updatedName);
            updateReq.setLocation(updatedLocation);
            updateReq.setDescription(updatedDescription);

            given()
                    .header("Authorization", "Bearer " + token)
                    .contentType(ContentType.JSON)
                    .body(updateReq)
                    .when()
                    .put("/trip/" + tripId)
                    .then()
                    .statusCode(200);

            var persisted = tripRepository.findById(tripId).orElseThrow();
            assertEquals(updatedName, persisted.getTripName());
            assertEquals(updatedLocation, persisted.getLocation());
            assertEquals(updatedDescription, persisted.getDescription());

            given()
                    .header("Authorization", "Bearer " + token)
                    .when()
                    .get("/trip/" + tripId)
                    .then()
                    .statusCode(200)
                    .body("data.tripName", equalTo(updatedName))
                    .body("data.location", equalTo(updatedLocation))
                    .body("data.description", equalTo(updatedDescription));
        } finally {
            deleteTripQuietly(token, tripId);
            deleteGroupQuietly(token, groupId);
        }
    }

    // Test Origin: AI-Assisted (Tool: Gemini 3.8 Flash on Antigravity)
    @Test
    void whenNonOwnerOrGroupMemberAttemptsUpdateOrDelete_thenAccessDeniedAndTripUnchanged() throws JSONException {
        String owner = uniqueName("svcTripOwner");
        String member = uniqueName("svcTripMember");
        String ownerToken = jwtHelper.obtainJwt(owner);
        String memberToken = jwtHelper.obtainJwt(member);
        String inviteCode = "TS-OWN-" + RUN_ID + "-" + SEQ.getAndIncrement();

        long groupId = createGroup(ownerToken, uniqueName("Shared Group"), inviteCode);
        String originalName = uniqueName("Protected Pass");
        String originalLocation = "Jackson, WY";
        long tripId = createTrip(ownerToken, groupId, originalName, originalLocation);

        try {
            given()
                    .header("Authorization", "Bearer " + memberToken)
                    .when()
                    .patch("/group/join/" + inviteCode)
                    .then()
                    .statusCode(200);

            UpdateTripRequest updateReq = new UpdateTripRequest();
            updateReq.setTripName("Member Overwrite");
            updateReq.setLocation("Victor, ID");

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

            var persisted = tripRepository.findById(tripId).orElseThrow();
            assertEquals(originalName, persisted.getTripName());
            assertEquals(originalLocation, persisted.getLocation());
        } finally {
            deleteTripQuietly(ownerToken, tripId);
            deleteGroupQuietly(ownerToken, groupId);
        }
    }

    // Test Origin: AI-Assisted (Tool: Gemini 3.8 Flash on Antigravity)
    @Test
    void whenGroupOwnerDeletesTrip_thenRepositoryRemovesTripAndSubsequentLookupReturnsNotFound() throws JSONException {
        String owner = uniqueName("svcTripDeleter");
        String token = jwtHelper.obtainJwt(owner);
        long groupId = createGroup(token, uniqueName("Delete Group"), "TS-DL-" + RUN_ID + "-" + SEQ.getAndIncrement());
        long tripId = createTrip(token, groupId, uniqueName("Temporary Trip"), "Moab, UT");

        try {
            given()
                    .header("Authorization", "Bearer " + token)
                    .when()
                    .delete("/trip/" + tripId)
                    .then()
                    .statusCode(200);

            assertFalse(tripRepository.findById(tripId).isPresent());

            given()
                    .header("Authorization", "Bearer " + token)
                    .when()
                    .get("/trip/" + tripId)
                    .then()
                    .statusCode(404);
        } finally {
            deleteTripQuietly(token, tripId);
            deleteGroupQuietly(token, groupId);
        }
    }

    // Test Origin: AI-Assisted (Tool: Gemini 3.8 Flash on Antigravity)
    @Test
    void whenOperatingOnNonExistentTripId_thenServiceThrowsNotFoundResponse() throws JSONException {
        String user = uniqueName("svcTripMissing");
        String token = jwtHelper.obtainJwt(user);
        long missingId = 999_999_999L;

        given()
                .header("Authorization", "Bearer " + token)
                .when()
                .get("/trip/" + missingId)
                .then()
                .statusCode(404);

        UpdateTripRequest updateReq = new UpdateTripRequest();
        updateReq.setTripName("Ghost");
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

    private long createTrip(String token, long groupId, String tripName, String location) throws JSONException {
        String startDate = LocalDate.now().plusMonths(6).toString();
        String endDate = LocalDate.now().plusMonths(6).plusDays(4).toString();

        CreateTripRequest req = new CreateTripRequest();
        req.setTripName(tripName);
        req.setLocation(location);
        req.setDates(List.of(startDate, endDate));
        req.setMaxPeople("6");
        req.setDescription("Backcountry itinerary");
        req.setIsPrivate("false");
        req.setActivities(List.of("Hiking", "Camping"));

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