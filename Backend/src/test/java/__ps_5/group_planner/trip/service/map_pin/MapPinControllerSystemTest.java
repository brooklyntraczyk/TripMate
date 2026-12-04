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
public class MapPinControllerSystemTest {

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

        guideUsername = uniqueName("pinGuide");
        guideToken = jwtHelper.obtainJwtWithRole(guideUsername, Role.GUIDE);
        otherGuideToken = jwtHelper.obtainJwtWithRole(uniqueName("pinGuideOther"), Role.GUIDE);
        userToken = jwtHelper.obtainJwtWithRole(uniqueName("pinUser"), Role.USER);
    }

    // Test Origin: AI-Assisted (Tool: Gemini 3.8 Flash on Antigravity)
    @Test
    void whenGuideCreatesUpdatesAndDeletesPin_thenLifecyclePersistsAndCleansUp() throws JSONException {
        Account expectedCreator = accountRepository.findByUsername(guideUsername).orElseThrow();
        String initialTitle = uniqueName("Ridge Overlook");
        long pinId = createPin(guideToken, initialTitle, "Trail viewpoint", "SCENIC", 42.0308, -93.6319);

        try {
            var createdEntity = mapPinRepository.findById(pinId).orElseThrow();
            assertEquals(expectedCreator.getId(), createdEntity.getCreator().getId());

            Response getResp = given()
                    .header("Authorization", "Bearer " + guideToken)
                    .when()
                    .get("/map-pin/" + pinId);

            getResp.then()
                    .statusCode(200)
                    .body("data.title", equalTo(initialTitle))
                    .body("data.category", equalTo("SCENIC"));

            String updatedTitle = uniqueName("Ridge Overlook Updated");
            UpdateMapPinRequest updateReq = new UpdateMapPinRequest();
            updateReq.setTitle(updatedTitle);
            updateReq.setDescription("Updated trail viewpoint");
            updateReq.setCategory("TRAIL");
            updateReq.setLatitude(42.0315);
            updateReq.setLongitude(-93.6325);

            given()
                    .header("Authorization", "Bearer " + guideToken)
                    .contentType(ContentType.JSON)
                    .body(updateReq)
                    .when()
                    .put("/map-pin/" + pinId)
                    .then()
                    .statusCode(200);

            Response afterUpdate = given()
                    .header("Authorization", "Bearer " + guideToken)
                    .when()
                    .get("/map-pin/" + pinId);

            afterUpdate.then().statusCode(200);
            JSONObject updatedData = new JSONObject(afterUpdate.getBody().asString()).getJSONObject("data");
            assertEquals(updatedTitle, updatedData.getString("title"));
            assertEquals("TRAIL", updatedData.getString("category"));
            assertEquals(42.0315, updatedData.getDouble("latitude"), 1e-6);
            assertEquals(-93.6325, updatedData.getDouble("longitude"), 1e-6);

            var persistedAfterUpdate = mapPinRepository.findById(pinId).orElseThrow();
            assertEquals(updatedTitle, persistedAfterUpdate.getTitle());
            assertEquals("TRAIL", persistedAfterUpdate.getCategory());
            assertEquals(42.0315, persistedAfterUpdate.getLatitude(), 1e-6);
            assertEquals(-93.6325, persistedAfterUpdate.getLongitude(), 1e-6);

            given()
                    .header("Authorization", "Bearer " + guideToken)
                    .when()
                    .delete("/map-pin/" + pinId)
                    .then()
                    .statusCode(200);

            assertFalse(mapPinRepository.findById(pinId).isPresent());
        } finally {
            deletePinQuietly(guideToken, pinId);
        }
    }

    // Test Origin: AI-Assisted (Tool: Gemini 3.8 Flash on Antigravity)
    @Test
    void whenNonGuideCreatesOrNonOwnerMutatesPin_thenAccessIsDenied() throws JSONException {
        String originalTitle = uniqueName("Guide Owned Camp");
        long pinId = createPin(guideToken, originalTitle, "Protected camp", "CAMPING", 44.4280, -110.5885);

        try {
            CreateMapPinRequest createReq = new CreateMapPinRequest();
            createReq.setTitle(uniqueName("Unauthorized Pin"));
            createReq.setDescription("Should be forbidden");
            createReq.setCategory("CAMPING");
            createReq.setLatitude(44.4280);
            createReq.setLongitude(-110.5885);

            given()
                    .header("Authorization", "Bearer " + userToken)
                    .contentType(ContentType.JSON)
                    .body(createReq)
                    .when()
                    .post("/map-pin")
                    .then()
                    .statusCode(403);

            UpdateMapPinRequest updateReq = new UpdateMapPinRequest();
            updateReq.setTitle("Unauthorized Edit");
            updateReq.setDescription("Tampered");
            updateReq.setCategory("CAMPING");
            updateReq.setLatitude(44.4280);
            updateReq.setLongitude(-110.5885);

            given()
                    .header("Authorization", "Bearer " + otherGuideToken)
                    .contentType(ContentType.JSON)
                    .body(updateReq)
                    .when()
                    .put("/map-pin/" + pinId)
                    .then()
                    .statusCode(403);

            assertEquals(originalTitle, mapPinRepository.findById(pinId).orElseThrow().getTitle());

            given()
                    .header("Authorization", "Bearer " + otherGuideToken)
                    .when()
                    .delete("/map-pin/" + pinId)
                    .then()
                    .statusCode(403);

            assertTrue(mapPinRepository.findById(pinId).isPresent());
        } finally {
            deletePinQuietly(guideToken, pinId);
        }
    }

    // Test Origin: AI-Assisted (Tool: Gemini 3.8 Flash on Antigravity)
    @Test
    void whenQueryingNearbyPinsWithRadiusAndCategory_thenFiltersByDistanceAndCategory() throws JSONException {
        double centerLat = 42.0266;
        double centerLon = -93.6465;

        long nearCampId = createPin(guideToken, uniqueName("Near Camp"), "Close campsite", "CAMPING", 42.0270, -93.6465);
        long nearWaterId = createPin(guideToken, uniqueName("Near Spring"), "Close water source", "WATER", 42.0268, -93.6460);
        long farCampId = createPin(guideToken, uniqueName("Far Camp"), "Distant campsite", "CAMPING", 45.0000, -93.6465);

        try {
            Response radiusOnlyResp = given()
                    .header("Authorization", "Bearer " + userToken)
                    .queryParam("latitude", centerLat)
                    .queryParam("longitude", centerLon)
                    .queryParam("radius", 5.0)
                    .when()
                    .get("/map-pin/nearby");

            radiusOnlyResp.then().statusCode(200);
            JSONArray nearbyPins = new JSONObject(radiusOnlyResp.getBody().asString()).getJSONArray("data");
            assertTrue(containsId(nearbyPins, nearCampId));
            assertTrue(containsId(nearbyPins, nearWaterId));
            assertFalse(containsId(nearbyPins, farCampId));

            Response filteredResp = given()
                    .header("Authorization", "Bearer " + userToken)
                    .queryParam("latitude", centerLat)
                    .queryParam("longitude", centerLon)
                    .queryParam("radius", 5.0)
                    .when()
                    .get("/map-pin/nearby/category/CAMPING");

            filteredResp.then().statusCode(200);
            JSONArray filteredPins = new JSONObject(filteredResp.getBody().asString()).getJSONArray("data");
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
    void whenOperatingOnNonExistentPin_thenReturnsNotFound() {
        long missingId = 999_999_999L;

        given()
                .header("Authorization", "Bearer " + userToken)
                .when()
                .get("/map-pin/" + missingId)
                .then()
                .statusCode(404);

        UpdateMapPinRequest updateReq = new UpdateMapPinRequest();
        updateReq.setTitle("Missing Pin");
        updateReq.setDescription("Does not exist");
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