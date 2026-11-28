package __ps_5.group_planner.trip.service.map_pin;

import __ps_5.group_planner.account.entity.Account;
import __ps_5.group_planner.account.enums.Role;
import __ps_5.group_planner.account.repository.AccountRepository;
import __ps_5.group_planner.map_pins.repository.MapPinRepository;
import __ps_5.group_planner.map_pins.request.CreateMapPinRequest;
import __ps_5.group_planner.map_pins.request.UpdateMapPinRequest;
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

import java.util.concurrent.atomic.AtomicInteger;

import static io.restassured.RestAssured.given;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class MapPinServiceIntegrationTest {

    private static final AtomicInteger SEQ = new AtomicInteger(1);

    @Autowired
    private AccountRepository accountRepository;

    @Autowired
    private MapPinRepository mapPinRepository;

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
    void whenGuideCreatesPin_thenCreatorIsAssignedAndPinAppearsInAllAndById() throws JSONException {
        String guideName = uniqueName("svcPinCreator");
        String guideToken = jwtHelper.obtainJwtWithRole(guideName, Role.GUIDE);
        Account expectedCreator = accountRepository.findByUsername(guideName).orElseThrow();
        String title = uniqueName("Creek Crossing");

        long pinId = createPin(guideToken, title, "WATER", 42.0285, -93.6420);

        try {
            var savedOpt = mapPinRepository.findById(pinId);
            assertTrue(savedOpt.isPresent());
            assertEquals(expectedCreator.getId(), savedOpt.get().getCreator().getId());

            Response byIdResp = given()
                    .header("Authorization", "Bearer " + guideToken)
                    .when()
                    .get("/map-pin/" + pinId);

            assertEquals(200, byIdResp.getStatusCode(), byIdResp.getBody().asString());
            JSONObject pinData = new JSONObject(byIdResp.getBody().asString()).getJSONObject("data");
            assertEquals(title, pinData.getString("title"));
            assertEquals("WATER", pinData.getString("category"));

            Response allResp = given()
                    .header("Authorization", "Bearer " + guideToken)
                    .when()
                    .get("/map-pin/all");

            assertEquals(200, allResp.getStatusCode());
            assertTrue(containsId(new JSONObject(allResp.getBody().asString()).getJSONArray("data"), pinId));
        } finally {
            deletePinQuietly(guideToken, pinId);
        }
    }

    // Test Origin: AI-Assisted (Tool: Gemini 3.8 Flash on Antigravity)
    @Test
    void whenOwnerUpdatesPin_thenRepositoryAndDtoReflectUpdatedValues() throws JSONException {
        String guideName = uniqueName("svcPinUpdater");
        String guideToken = jwtHelper.obtainJwtWithRole(guideName, Role.GUIDE);
        long pinId = createPin(guideToken, uniqueName("Basecamp"), "CAMP", 42.0300, -93.6300);

        try {
            String updatedTitle = uniqueName("Basecamp North");
            UpdateMapPinRequest updateReq = new UpdateMapPinRequest();
            updateReq.setTitle(updatedTitle);
            updateReq.setCategory("CAMP");
            updateReq.setLatitude(42.0310);
            updateReq.setLongitude(-93.6310);

            Response updateResp = given()
                    .header("Authorization", "Bearer " + guideToken)
                    .contentType(ContentType.JSON)
                    .body(updateReq)
                    .when()
                    .put("/map-pin/" + pinId);

            assertEquals(200, updateResp.getStatusCode(), updateResp.getBody().asString());

            var persisted = mapPinRepository.findById(pinId).orElseThrow();
            assertEquals(updatedTitle, persisted.getTitle());
            assertEquals(42.0310, persisted.getLatitude(), 1e-6);
            assertEquals(-93.6310, persisted.getLongitude(), 1e-6);
        } finally {
            deletePinQuietly(guideToken, pinId);
        }
    }

    // Test Origin: AI-Assisted (Tool: Gemini 3.8 Flash on Antigravity)
    @Test
    void whenNonOwnerAttemptsUpdateOrDelete_thenDeniedAndPinRemainsUnchanged() throws JSONException {
        String ownerName = uniqueName("svcPinOwner");
        String otherName = uniqueName("svcPinIntruder");
        String ownerToken = jwtHelper.obtainJwtWithRole(ownerName, Role.GUIDE);
        String otherToken = jwtHelper.obtainJwtWithRole(otherName, Role.GUIDE);

        String originalTitle = uniqueName("Protected Vista");
        long pinId = createPin(ownerToken, originalTitle, "VIEW", 42.0350, -93.6400);

        try {
            UpdateMapPinRequest updateReq = new UpdateMapPinRequest();
            updateReq.setTitle("Tampered Vista");
            updateReq.setCategory("VIEW");
            updateReq.setLatitude(42.0350);
            updateReq.setLongitude(-93.6400);

            given()
                    .header("Authorization", "Bearer " + otherToken)
                    .contentType(ContentType.JSON)
                    .body(updateReq)
                    .when()
                    .put("/map-pin/" + pinId)
                    .then()
                    .statusCode(403);

            given()
                    .header("Authorization", "Bearer " + otherToken)
                    .when()
                    .delete("/map-pin/" + pinId)
                    .then()
                    .statusCode(403);

            var persisted = mapPinRepository.findById(pinId).orElseThrow();
            assertEquals(originalTitle, persisted.getTitle());
        } finally {
            deletePinQuietly(ownerToken, pinId);
        }
    }

    // Test Origin: AI-Assisted (Tool: Gemini 3.8 Flash on Antigravity)
    @Test
    void whenFilteringPinsByRadiusAndCategory_thenOnlyMatchingPinsAreReturned() throws JSONException {
        String guideName = uniqueName("svcGeoPinGuide");
        String guideToken = jwtHelper.obtainJwtWithRole(guideName, Role.GUIDE);

        double centerLat = 42.0260;
        double centerLon = -93.6465;

        long nearbyTrailId = createPin(guideToken, uniqueName("NearTrail"), "TRAIL", 42.0272, -93.6472);
        long nearbyCampId = createPin(guideToken, uniqueName("NearCamp"), "CAMP", 42.0264, -93.6458);
        long distantTrailId = createPin(guideToken, uniqueName("FarTrail"), "TRAIL", 43.4500, -94.9000);

        try {
            Response radiusResp = given()
                    .header("Authorization", "Bearer " + guideToken)
                    .queryParam("latitude", centerLat)
                    .queryParam("longitude", centerLon)
                    .queryParam("radius", 5.0)
                    .when()
                    .get("/map-pin/nearby");

            assertEquals(200, radiusResp.getStatusCode(), radiusResp.getBody().asString());
            JSONArray radiusPins = new JSONObject(radiusResp.getBody().asString()).getJSONArray("data");
            assertTrue(containsId(radiusPins, nearbyTrailId));
            assertTrue(containsId(radiusPins, nearbyCampId));
            assertFalse(containsId(radiusPins, distantTrailId));

            Response filteredResp = given()
                    .header("Authorization", "Bearer " + guideToken)
                    .queryParam("latitude", centerLat)
                    .queryParam("longitude", centerLon)
                    .queryParam("radius", 5.0)
                    .when()
                    .get("/map-pin/nearby/category/TRAIL");

            assertEquals(200, filteredResp.getStatusCode(), filteredResp.getBody().asString());
            JSONArray filteredPins = new JSONObject(filteredResp.getBody().asString()).getJSONArray("data");
            assertTrue(containsId(filteredPins, nearbyTrailId));
            assertFalse(containsId(filteredPins, nearbyCampId));
            assertFalse(containsId(filteredPins, distantTrailId));
        } finally {
            deletePinQuietly(guideToken, nearbyTrailId);
            deletePinQuietly(guideToken, nearbyCampId);
            deletePinQuietly(guideToken, distantTrailId);
        }
    }

    // Test Origin: AI-Assisted (Tool: Gemini 3.8 Flash on Antigravity)
    @Test
    void whenOwnerDeletesPin_thenPinIsRemovedFromDatabaseAndSubsequentGetReturnsNotFound() throws JSONException {
        String guideName = uniqueName("svcPinDeleter");
        String guideToken = jwtHelper.obtainJwtWithRole(guideName, Role.GUIDE);
        long pinId = createPin(guideToken, uniqueName("Temporary Pin"), "CAMP", 42.0290, -93.6350);

        Response deleteResp = given()
                .header("Authorization", "Bearer " + guideToken)
                .when()
                .delete("/map-pin/" + pinId);

        assertEquals(200, deleteResp.getStatusCode(), deleteResp.getBody().asString());
        assertFalse(mapPinRepository.findById(pinId).isPresent());

        given()
                .header("Authorization", "Bearer " + guideToken)
                .when()
                .get("/map-pin/" + pinId)
                .then()
                .statusCode(404);
    }

    private String uniqueName(String prefix) {
        return prefix + "_" + SEQ.getAndIncrement();
    }

    private long createPin(String token, String title, String category, double lat, double lon) throws JSONException {
        CreateMapPinRequest req = new CreateMapPinRequest();
        req.setTitle(title);
        req.setCategory(category);
        req.setLatitude(lat);
        req.setLongitude(lon);

        Response res = given()
                .header("Authorization", "Bearer " + token)
                .contentType(ContentType.JSON)
                .body(req)
                .when()
                .post("/map-pin");

        assertEquals(200, res.getStatusCode(), res.getBody().asString());
        long id = new JSONObject(res.getBody().asString()).getLong("data");
        assertTrue(id > 0);
        return id;
    }

    private boolean containsId(JSONArray array, long targetId) throws JSONException {
        for (int i = 0; i < array.length(); i++) {
            if (array.getJSONObject(i).optLong("id", -1L) == targetId) {
                return true;
            }
        }
        return false;
    }

    private void deletePinQuietly(String token, long pinId) {
        if (pinId > 0) {
            given()
                    .header("Authorization", "Bearer " + token)
                    .when()
                    .delete("/map-pin/" + pinId);
        }
    }
}