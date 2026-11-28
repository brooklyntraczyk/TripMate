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

import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import static io.restassured.RestAssured.given;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class TripControllerIntegrationTest {

    private static final AtomicInteger SEQ = new AtomicInteger(1);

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
        long groupId = createGroup(ownerToken, uniqueName("Trip Group"), "TRP-CTL-" + SEQ.getAndIncrement());
        String initialName = uniqueName("Glacier Basin");
        long tripId = createTrip(ownerToken, groupId, initialName, "Many Glacier, MT");

        try {
            Response getResp = given()
                    .header("Authorization", "Bearer " + ownerToken)
                    .when()
                    .get("/trip/" + tripId);

            assertEquals(200, getResp.getStatusCode(), getResp.getBody().asString());
            JSONObject tripData = new JSONObject(getResp.getBody().asString()).getJSONObject("data");
            assertEquals(tripId, tripData.getLong("id"));
            assertEquals(initialName, tripData.getString("tripName"));
            assertEquals("Many Glacier, MT", tripData.getString("location"));

            Response allResp = given()
                    .header("Authorization", "Bearer " + ownerToken)
                    .when()
                    .get("/trip/all");

            assertEquals(200, allResp.getStatusCode());
            assertTrue(containsId(new JSONObject(allResp.getBody().asString()).getJSONArray("data"), tripId));

            String updatedName = uniqueName("Glacier Basin Extended");
            UpdateTripRequest updateReq = new UpdateTripRequest();
            updateReq.setTripName(updatedName);
            updateReq.setLocation("Many Glacier, MT");

            Response updateResp = given()
                    .header("Authorization", "Bearer " + ownerToken)
                    .contentType(ContentType.JSON)
                    .body(updateReq)
                    .when()
                    .put("/trip/" + tripId);

            assertEquals(200, updateResp.getStatusCode(), updateResp.getBody().asString());

            JSONObject afterUpdate = new JSONObject(
                    given().header("Authorization", "Bearer " + ownerToken)
                            .when().get("/trip/" + tripId).getBody().asString()
            ).getJSONObject("data");
            assertEquals(updatedName, afterUpdate.getString("tripName"));

            Response deleteResp = given()
                    .header("Authorization", "Bearer " + ownerToken)
                    .when()
                    .delete("/trip/" + tripId);

            assertEquals(200, deleteResp.getStatusCode(), deleteResp.getBody().asString());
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

        long groupId = createGroup(ownerToken, uniqueName("Private Trip Group"), "TRP-SEC-" + SEQ.getAndIncrement());
        String originalTitle = uniqueName("North Cascades Traverse");
        long tripId = createTrip(ownerToken, groupId, originalTitle, "Marblemount, WA");

        try {
            UpdateTripRequest updateReq = new UpdateTripRequest();
            updateReq.setTripName("Unauthorized Rename");
            updateReq.setLocation("Marblemount, WA");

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

            assertTrue(tripRepository.findById(tripId).isPresent());
            assertEquals(originalTitle, tripRepository.findById(tripId).orElseThrow().getTripName());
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

    private long createTrip(String token, long groupId, String tripName, String location) throws JSONException {
        CreateTripRequest req = new CreateTripRequest();
        req.setTripName(tripName);
        req.setLocation(location);
        req.setDates(List.of("2027-07-01", "2027-07-05"));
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

        assertEquals(200, res.getStatusCode(), res.getBody().asString());
        return new JSONObject(res.getBody().asString()).getLong("data");
    }

    private boolean containsId(JSONArray array, long targetId) throws JSONException {
        for (int i = 0; i < array.length(); i++) {
            if (array.getJSONObject(i).optLong("id", -1L) == targetId) {
                return true;
            }
        }
        return false;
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