package __ps_5.group_planner.trip.service.map_pins;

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
public class MapPinControllerIntegrationTest {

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
    void whenGuideCreatesUpdatesAndDeletesPin_thenLifecyclePersistsAndRemovesPin() throws JSONException {
        String guide = uniqueName("pinGuide");
        String guideToken = jwtHelper.obtainJwtWithRole(guide, Role.GUIDE);

        long pinId = createPin(guideToken, uniqueName("Ridge Overlook"), "TRAIL", 42.0308, -93.6319);

        try {
            Response getResp = given()
                    .header("Authorization", "Bearer " + guideToken)
                    .when()
                    .get("/map-pin/" + pinId);

            assertEquals(200, getResp.getStatusCode(), getResp.getBody().asString());
            JSONObject pinData = new JSONObject(getResp.getBody().asString()).getJSONObject("data");
            assertEquals(pinId, pinData.getLong("id"));
            assertEquals("TRAIL", pinData.getString("category"));

            UpdateMapPinRequest updateReq = new UpdateMapPinRequest();
            updateReq.setTitle("Ridge Overlook Updated");
            updateReq.setCategory("TRAIL");
            updateReq.setLatitude(42.0315);
            updateReq.setLongitude(-93.6325);

            Response updateResp = given()
                    .header("Authorization", "Bearer " + guideToken)
                    .contentType(ContentType.JSON)
                    .body(updateReq)
                    .when()
                    .put("/map-pin/" + pinId);

            assertEquals(200, updateResp.getStatusCode(), updateResp.getBody().asString());

            JSONObject updatedData = new JSONObject(
                    given().header("Authorization", "Bearer " + guideToken).when().get("/map-pin/" + pinId).getBody().asString()
            ).getJSONObject("data");
            assertEquals("Ridge Overlook Updated", updatedData.getString("title"));
            assertEquals(42.0315, updatedData.getDouble("latitude"), 1e-6);

            Response deleteResp = given()
                    .header("Authorization", "Bearer " + guideToken)
                    .when()
                    .delete("/map-pin/" + pinId);

            assertEquals(200, deleteResp.getStatusCode(), deleteResp.getBody().asString());
            assertFalse(mapPinRepository.findById(pinId).isPresent());
        } finally {
            deletePinQuietly(guideToken, pinId);
        }
    }

    // Test Origin: AI-Assisted (Tool: Gemini 3.8 Flash on Antigravity)
    @Test
    void whenQueryingNearbyPinsWithRadiusAndCategory_thenFiltersByDistanceAndCategory() throws JSONException {
        String guide = uniqueName("geoGuide");
        String guideToken = jwtHelper.obtainJwtWithRole(guide, Role.GUIDE);

        double baseLat = 42.0260;
        double baseLon = -93.6465;

        String nearCampTitle = uniqueName("NearCamp");
        String nearWaterTitle = uniqueName("NearWater");
        String farCampTitle = uniqueName("FarCamp");

        long nearCampId = createPin(guideToken, nearCampTitle, "CAMP", 42.0270, -93.6470);
        long nearWaterId = createPin(guideToken, nearWaterTitle, "WATER", 42.0265, -93.6455);
        long farCampId = createPin(guideToken, farCampTitle, "CAMP", 43.5000, -95.0000);

        try {
            Response nearbyResp = given()
                    .header("Authorization", "Bearer " + guideToken)
                    .queryParam("latitude", baseLat)
                    .queryParam("longitude", baseLon)
                    .queryParam("radius", 5.0)
                    .when()
                    .get("/map-pin/nearby");

            assertEquals(200, nearbyResp.getStatusCode(), nearbyResp.getBody().asString());
            JSONArray nearbyPins = new JSONObject(nearbyResp.getBody().asString()).getJSONArray("data");
            assertTrue(containsId(nearbyPins, nearCampId));
            assertTrue(containsId(nearbyPins, nearWaterId));
            assertFalse(containsId(nearbyPins, farCampId));

            Response categoryResp = given()
                    .header("Authorization", "Bearer " + guideToken)
                    .queryParam("latitude", baseLat)
                    .queryParam("longitude", baseLon)
                    .queryParam("radius", 5.0)
                    .when()
                    .get("/map-pin/nearby/category/CAMP");

            assertEquals(200, categoryResp.getStatusCode(), categoryResp.getBody().asString());
            JSONArray campPins = new JSONObject(categoryResp.getBody().asString()).getJSONArray("data");
            assertTrue(containsId(campPins, nearCampId));
            assertFalse(containsId(campPins, nearWaterId));
            assertFalse(containsId(campPins, farCampId));
        } finally {
            deletePinQuietly(guideToken, nearCampId);
            deletePinQuietly(guideToken, nearWaterId);
            deletePinQuietly(guideToken, farCampId);
        }
    }

    // Test Origin: AI-Assisted (Tool: Gemini 3.8 Flash on Antigravity)
    @Test
    void whenNonGuideCreatesOrNonOwnerMutatesPin_thenAccessIsDenied() throws JSONException {
        String guide = uniqueName("ownerGuide");
        String otherGuide = uniqueName("otherGuide");
        String standardUser = uniqueName("pinUser");

        String guideToken = jwtHelper.obtainJwtWithRole(guide, Role.GUIDE);
        String otherGuideToken = jwtHelper.obtainJwtWithRole(otherGuide, Role.GUIDE);
        String userToken = jwtHelper.obtainJwtWithRole(standardUser, Role.USER);

        CreateMapPinRequest createReq = buildPinRequest(uniqueName("Pin"), "CAMP", 42.0308, -93.6319);

        given()
                .header("Authorization", "Bearer " + userToken)
                .contentType(ContentType.JSON)
                .body(createReq)
                .when()
                .post("/map-pin")
                .then()
                .statusCode(403);

        long pinId = createPin(guideToken, uniqueName("OwnedPin"), "CAMP", 42.0308, -93.6319);

        try {
            UpdateMapPinRequest updateReq = new UpdateMapPinRequest();
            updateReq.setTitle("Unauthorized Edit");
            updateReq.setCategory("CAMP");
            updateReq.setLatitude(42.0308);
            updateReq.setLongitude(-93.6319);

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

            assertTrue(mapPinRepository.findById(pinId).isPresent());
        } finally {
            deletePinQuietly(guideToken, pinId);
        }
    }

    // Test Origin: AI-Assisted (Tool: Gemini 3.8 Flash on Antigravity)
    @Test
    void whenRequestingOrMutatingNonExistentPin_thenReturnsNotFound() throws JSONException {
        String guide = uniqueName("missingPinGuide");
        String guideToken = jwtHelper.obtainJwtWithRole(guide, Role.GUIDE);
        long missingId = 999_999_999L;

        given()
                .header("Authorization", "Bearer " + guideToken)
                .when()
                .get("/map-pin/" + missingId)
                .then()
                .statusCode(404);

        UpdateMapPinRequest updateReq = new UpdateMapPinRequest();
        updateReq.setTitle("Ghost Pin");
        updateReq.setCategory("CAMP");
        updateReq.setLatitude(42.0308);
        updateReq.setLongitude(-93.6319);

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
        return prefix + "_" + SEQ.getAndIncrement();
    }

    private CreateMapPinRequest buildPinRequest(String title, String category, double lat, double lon) {
        CreateMapPinRequest req = new CreateMapPinRequest();
        req.setTitle(title);
        req.setCategory(category);
        req.setLatitude(lat);
        req.setLongitude(lon);
        return req;
    }

    private long createPin(String token, String title, String category, double lat, double lon) throws JSONException {
        Response res = given()
                .header("Authorization", "Bearer " + token)
                .contentType(ContentType.JSON)
                .body(buildPinRequest(title, category, lat, lon))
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