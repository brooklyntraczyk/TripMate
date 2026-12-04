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

import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class MapPinServiceSystemTest {

    private static final AtomicInteger SEQ = new AtomicInteger(1);
    private static final String RUN_ID = UUID.randomUUID().toString().substring(0, 8);

    @Autowired
    private AccountRepository accountRepository;

    @Autowired
    private MapPinRepository mapPinRepository;

    @LocalServerPort
    private int port;

    private String guideUsername;
    private String guideToken;
    private String otherGuideToken;
    private String userToken;

    @BeforeEach
    void setUp() throws JSONException {
        RestAssured.baseURI = "http://localhost";
        RestAssured.port = port;
        JwtTestHelper jwtHelper = new JwtTestHelper(accountRepository);

        guideUsername = uniqueName("svcPinGuide");
        guideToken = jwtHelper.obtainJwtWithRole(guideUsername, Role.GUIDE);
        otherGuideToken = jwtHelper.obtainJwtWithRole(uniqueName("svcPinGuideOther"), Role.GUIDE);
        userToken = jwtHelper.obtainJwtWithRole(uniqueName("svcPinUser"), Role.USER);
    }

    // Test Origin: AI-Assisted (Tool: Gemini 3.8 Flash on Antigravity)
    @Test
    void whenGuideCreatesUpdatesAndDeletesPin_thenRepositoryAndApiReflectChanges() throws JSONException {
        Account expectedCreator = accountRepository.findByUsername(guideUsername).orElseThrow();
        String initialTitle = uniqueName("Overlook");
        long pinId = createPin(guideToken, initialTitle, "Scenic point", "SCENIC", 42.0300, -93.6300);

        try {
            var created = mapPinRepository.findById(pinId).orElseThrow();
            assertEquals(expectedCreator.getId(), created.getCreator().getId());
            assertEquals(initialTitle, created.getTitle());
            assertEquals("SCENIC", created.getCategory());
            assertEquals(42.0300, created.getLatitude(), 1e-6);
            assertEquals(-93.6300, created.getLongitude(), 1e-6);

            String updatedTitle = uniqueName("Overlook Updated");
            UpdateMapPinRequest updateReq = new UpdateMapPinRequest();
            updateReq.setTitle(updatedTitle);
            updateReq.setDescription("Updated camp spot");
            updateReq.setCategory("CAMP");
            updateReq.setLatitude(42.0310);
            updateReq.setLongitude(-93.6310);

            given()
                    .header("Authorization", "Bearer " + guideToken)
                    .contentType(ContentType.JSON)
                    .body(updateReq)
                    .when()
                    .put("/map-pin/" + pinId)
                    .then()
                    .statusCode(200);

            var updated = mapPinRepository.findById(pinId).orElseThrow();
            assertEquals(updatedTitle, updated.getTitle());
            assertEquals("CAMP", updated.getCategory());
            assertEquals(42.0310, updated.getLatitude(), 1e-6);
            assertEquals(-93.6310, updated.getLongitude(), 1e-6);

            given()
                    .header("Authorization", "Bearer " + guideToken)
                    .when()
                    .delete("/map-pin/" + pinId)
                    .then()
                    .statusCode(200);

            assertFalse(mapPinRepository.findById(pinId).isPresent());
            given()
                    .header("Authorization", "Bearer " + guideToken)
                    .when()
                    .get("/map-pin/" + pinId)
                    .then()
                    .statusCode(404);
        } finally {
            deletePinQuietly(guideToken, pinId);
        }
    }

    // Test Origin: AI-Assisted (Tool: Gemini 3.8 Flash on Antigravity)
    @Test
    void whenNonOwnerGuideAttemptsUpdateOrDelete_thenForbiddenAndPinUnchanged() throws JSONException {
        String originalTitle = uniqueName("Protected Pin");
        long pinId = createPin(guideToken, originalTitle, "Original desc", "TRAIL", 43.1000, -94.1000);

        try {
            UpdateMapPinRequest updateReq = new UpdateMapPinRequest();
            updateReq.setTitle("Tampered Title");
            updateReq.setDescription("Tampered desc");
            updateReq.setCategory("WATER");
            updateReq.setLatitude(45.5555);
            updateReq.setLongitude(-95.5555);

            given()
                    .header("Authorization", "Bearer " + otherGuideToken)
                    .contentType(ContentType.JSON)
                    .body(updateReq)
                    .when()
                    .put("/map-pin/" + pinId)
                    .then()
                    .statusCode(403);

            given()
                    .header("Authorization", "Bearer " + otherGuideToken)
                    .when()
                    .delete("/map-pin/" + pinId)
                    .then()
                    .statusCode(403);

            var persisted = mapPinRepository.findById(pinId).orElseThrow();
            assertEquals(originalTitle, persisted.getTitle());
            assertEquals("TRAIL", persisted.getCategory());
            assertEquals(43.1000, persisted.getLatitude(), 1e-6);
            assertEquals(-94.1000, persisted.getLongitude(), 1e-6);
        } finally {
            deletePinQuietly(guideToken, pinId);
        }
    }

    // Test Origin: AI-Assisted (Tool: Gemini 3.8 Flash on Antigravity)
    @Test
    void whenQueryingNearbyPinsWithRadiusAndCategory_thenFiltersByDistanceAndCategory() throws JSONException {
        double centerLat = 42.0266;
        double centerLon = -93.6465;

        long nearCampId = createPin(guideToken, uniqueName("Near Camp"), "Close camp", "CAMP", 42.0270, -93.6465);
        long nearWaterId = createPin(guideToken, uniqueName("Near Water"), "Close water", "WATER", 42.0268, -93.6460);
        long farCampId = createPin(guideToken, uniqueName("Far Camp"), "Far camp", "CAMP", 45.0000, -93.6465);

        try {
            Response radiusResp = given()
                    .header("Authorization", "Bearer " + userToken)
                    .queryParam("latitude", centerLat)
                    .queryParam("longitude", centerLon)
                    .queryParam("radius", 5.0)
                    .when()
                    .get("/map-pin/nearby");

            radiusResp.then().statusCode(200);
            JSONArray nearbyPins = new JSONObject(radiusResp.getBody().asString()).getJSONArray("data");
            assertTrue(containsId(nearbyPins, nearCampId));
            assertTrue(containsId(nearbyPins, nearWaterId));
            assertFalse(containsId(nearbyPins, farCampId));

            Response categoryResp = given()
                    .header("Authorization", "Bearer " + userToken)
                    .queryParam("latitude", centerLat)
                    .queryParam("longitude", centerLon)
                    .queryParam("radius", 5.0)
                    .when()
                    .get("/map-pin/nearby/category/CAMP");

            categoryResp.then().statusCode(200);
            JSONArray filteredPins = new JSONObject(categoryResp.getBody().asString()).getJSONArray("data");
            assertTrue(containsId(filteredPins, nearCampId));
            assertFalse(containsId(filteredPins, nearWaterId));
            assertFalse(containsId(filteredPins, farCampId));
        } finally {
            deletePinQuietly(guideToken, nearCampId);
            deletePinQuietly(guideToken, nearWaterId);
            deletePinQuietly(guideToken, farCampId);
        }
    }

    // Test Origin: AI-Assisted (Tool: Gemini 3.8 Flash on Antigravity)
    @Test
    void whenOperatingOnMissingPin_thenReturnsNotFound() {
        long missingId = 999_999_999L;

        given()
                .header("Authorization", "Bearer " + userToken)
                .when()
                .get("/map-pin/" + missingId)
                .then()
                .statusCode(404)
                .body("data", equalTo(null));

        UpdateMapPinRequest updateReq = new UpdateMapPinRequest();
        updateReq.setTitle("Missing");
        updateReq.setDescription("Missing");
        updateReq.setCategory("TRAIL");
        updateReq.setLatitude(42.0);
        updateReq.setLongitude(-93.6);

        given()
                .header("Authorization", "Bearer " + guideToken)
                .contentType(ContentType.JSON)
                .body(updateReq)
                .when()
                .put("/map-pin/" + missingId)
                .then()
                .statusCode(404);

        given()
                .header("Authorization", "Bearer " + guideToken)
                .when()
                .delete("/map-pin/" + missingId)
                .then()
                .statusCode(404);
    }

    private String uniqueName(String prefix) {
        return prefix + "_" + RUN_ID + "_" + SEQ.getAndIncrement();
    }

    private long createPin(String token, String title, String description, String category, double lat, double lon) throws JSONException {
        CreateMapPinRequest req = new CreateMapPinRequest();
        req.setTitle(title);
        req.setDescription(description);
        req.setCategory(category);
        req.setLatitude(lat);
        req.setLongitude(lon);

        Response res = given()
                .header("Authorization", "Bearer " + token)
                .contentType(ContentType.JSON)
                .body(req)
                .when()
                .post("/map-pin");

        res.then().statusCode(200);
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

    private void deletePinQuietly(String token, long pinId) {
        if (pinId > 0) {
            given()
                    .header("Authorization", "Bearer " + token)
                    .when()
                    .delete("/map-pin/" + pinId);
        }
    }
}