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
public class TripControllerSystemTest {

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
    void whenOwnerRetrievesUpdatesAndDeletesTrip_thenLifecyclePersistsAndRemovesTrip() throws JSONException {
        String owner = uniqueName("tripOwner");
        String ownerToken = jwtHelper.obtainJwt(owner);
        long groupId = createGroup(ownerToken, uniqueName("Trip Group"), "TRP-CTL-" + RUN_ID + "-" + SEQ.getAndIncrement());
        String initialName = uniqueName("Glacier Basin");
        String initialLocation = "Many Glacier, MT";
        long tripId = createTrip(ownerToken, groupId, initialName, initialLocation);

        try {
            Response getResp = given()
                    .header("Authorization", "Bearer " + ownerToken)
                    .when()
                    .get("/trip/" + tripId);

            getResp.then()
                    .statusCode(200)
                    .body("data.id", equalTo((int) tripId))
                    .body("data.tripName", equalTo(initialName))
                    .body("data.location", equalTo(initialLocation));

            Response allResp = given()
                    .header("Authorization", "Bearer " + ownerToken)
                    .when()
                    .get("/trip/all");

            allResp.then().statusCode(200);
            JSONObject listedTrip = findById(new JSONObject(allResp.getBody().asString()).getJSONArray("data"), tripId);
            assertNotNull(listedTrip);
            assertEquals(initialName, listedTrip.getString("tripName"));
            assertEquals(initialLocation, listedTrip.getString("location"));

            String updatedName = uniqueName("Glacier Basin Extended");
            String updatedLocation = "East Glacier Park, MT";
            UpdateTripRequest updateReq = new UpdateTripRequest();
            updateReq.setTripName(updatedName);
            updateReq.setLocation(updatedLocation);

            given()
                    .header("Authorization", "Bearer " + ownerToken)
                    .contentType(ContentType.JSON)
                    .body(updateReq)
                    .when()
                    .put("/trip/" + tripId)
                    .then()
                    .statusCode(200);

            var afterUpdateEntity = tripRepository.findById(tripId).orElseThrow();
            assertEquals(updatedName, afterUpdateEntity.getTripName());
            assertEquals(updatedLocation, afterUpdateEntity.getLocation());

            Response afterUpdateResp = given()
                    .header("Authorization", "Bearer " + ownerToken)
                    .when()
                    .get("/trip/" + tripId);

            afterUpdateResp.then()
                    .statusCode(200)
                    .body("data.tripName", equalTo(updatedName))
                    .body("data.location", equalTo(updatedLocation));

            given()
                    .header("Authorization", "Bearer " + ownerToken)
                    .when()
                    .delete("/trip/" + tripId)
                    .then()
                    .statusCode(200);

            assertFalse(tripRepository.findById(tripId).isPresent());
        } finally {
            deleteTripQuietly(ownerToken, tripId);
            deleteGroupQuietly(ownerToken, groupId);
        }
    }

    // Test Origin: AI-Assisted (Tool: Gemini 3.8 Flash on Antigravity)
    @Test
    void whenNonOwnerAttemptsUpdateOrDeleteTrip_thenForbiddenIsReturnedAndTripRemainsUnchanged() throws JSONException {
        String owner = uniqueName("tripSecOwner");
        String intruder = uniqueName("tripSecIntruder");
        String ownerToken = jwtHelper.obtainJwt(owner);
        String intruderToken = jwtHelper.obtainJwt(intruder);

        long groupId = createGroup(ownerToken, uniqueName("Private Trip Group"), "TRP-SEC-" + RUN_ID + "-" + SEQ.getAndIncrement());
        String originalTitle = uniqueName("North Cascades Traverse");
        String originalLocation = "Marblemount, WA";
        long tripId = createTrip(ownerToken, groupId, originalTitle, originalLocation);

        try {
            UpdateTripRequest updateReq = new UpdateTripRequest();
            updateReq.setTripName("Unauthorized Rename");
            updateReq.setLocation("Stehekin, WA");

            given()
                    .header("Authorization", "Bearer " + intruderToken)
                    .contentType(ContentType.JSON)
                    .body(updateReq)
                    .when()
                    .put("/trip/" + tripId)
                    .then()
                    .statusCode(403);

            given()
                    .header("Authorization", "Bearer " + intruderToken)
                    .when()
                    .delete("/trip/" + tripId)
                    .then()
                    .statusCode(403);

            var persisted = tripRepository.findById(tripId).orElseThrow();
            assertEquals(originalTitle, persisted.getTripName());
            assertEquals(originalLocation, persisted.getLocation());
        } finally {
            deleteTripQuietly(ownerToken, tripId);
            deleteGroupQuietly(ownerToken, groupId);
        }
    }

    // Test Origin: AI-Assisted (Tool: Gemini 3.8 Flash on Antigravity)
    @Test
    void whenRequestingUpdatingOrDeletingNonExistentTrip_thenReturnsNotFound() throws JSONException {
        String user = uniqueName("tripMissingUser");
        String token = jwtHelper.obtainJwt(user);
        long missingId = 999_999_999L;

        given()
                .header("Authorization", "Bearer " + token)
                .when()
                .get("/trip/" + missingId)
                .then()
                .statusCode(404);

        UpdateTripRequest updateReq = new UpdateTripRequest();
        updateReq.setTripName("Missing Trip");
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

    // Test Origin: AI-Assisted (Tool: Gemini 3.8 Flash on Antigravity)
    @Test
    void whenUnauthenticatedRequestHitsTripEndpoints_thenRejected() {
        given().when().get("/trip/all").then().statusCode(403);
        given().when().get("/trip/1").then().statusCode(403);
        given().contentType(ContentType.JSON).body(new UpdateTripRequest())
                .when().put("/trip/1").then().statusCode(403);
        given().when().delete("/trip/1").then().statusCode(403);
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