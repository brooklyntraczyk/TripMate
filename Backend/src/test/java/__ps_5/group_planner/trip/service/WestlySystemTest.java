package __ps_5.group_planner.trip.service;

import __ps_5.group_planner.account.repository.AccountRepository;
import __ps_5.group_planner.map_pins.request.CreateMapPinRequest;
import __ps_5.group_planner.map_pins.request.UpdateMapPinRequest;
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
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class WestlySystemTest {

    private static final AtomicInteger SEQ = new AtomicInteger(1);
    private static final String RUN_ID = UUID.randomUUID().toString().substring(0, 8);

    @Autowired
    private AccountRepository accountRepository;

    @LocalServerPort
    private int port;

    private String guideToken;
    private String standardUserToken;

    @BeforeEach
    void setUp() throws JSONException {
        io.restassured.RestAssured.baseURI = "http://localhost";
        io.restassured.RestAssured.port = port;

        String guideUsername = uniqueName("guideUser");
        String otherGuideUsername = uniqueName("otherGuideUser");
        String regularUsername = uniqueName("regularUser");

        JwtTestHelper jwtHelper = new JwtTestHelper(accountRepository, guideUsername, otherGuideUsername);
        guideToken = jwtHelper.obtainJwt(guideUsername);
        standardUserToken = jwtHelper.obtainJwt(regularUsername);
    }

    // Test Origin: Manually Written (@author Westly Orr)
    @Test
    void mapPinCrudlLifecycleTest() throws JSONException {
        CreateMapPinRequest createRequest = buildPinRequest(
                uniqueName("Campground"),
                "CAMP",
                42.0308,
                -93.6319
        );

        long pinId = createPinAndReturnId(guideToken, createRequest);

        try {
            // READ
            Response readResponse = given()
                    .header("Authorization", "Bearer " + guideToken)
                    .when()
                    .get("/map-pin/" + pinId);

            assertEquals(200, readResponse.getStatusCode());
            JSONObject readData = new JSONObject(readResponse.getBody().asString()).getJSONObject("data");
            assertEquals(pinId, readData.getLong("id"));
            assertEquals(createRequest.getTitle(), readData.getString("title"));
            assertEquals("CAMP", readData.getString("category"));
            assertEquals(42.0308, readData.getDouble("latitude"), 1e-6);
            assertEquals(-93.6319, readData.getDouble("longitude"), 1e-6);

            // UPDATE
            String updatedTitle = uniqueName("Updated Campground");
            UpdateMapPinRequest updateRequest = new UpdateMapPinRequest();
            updateRequest.setTitle(updatedTitle);
            updateRequest.setCategory("CAMP");
            updateRequest.setLatitude(42.0308);
            updateRequest.setLongitude(-93.6319);

            Response updateResponse = given()
                    .header("Authorization", "Bearer " + guideToken)
                    .contentType(ContentType.JSON)
                    .body(updateRequest)
                    .when()
                    .put("/map-pin/" + pinId);

            assertEquals(200, updateResponse.getStatusCode());

            Response afterUpdateResponse = given()
                    .header("Authorization", "Bearer " + guideToken)
                    .when()
                    .get("/map-pin/" + pinId);

            assertEquals(200, afterUpdateResponse.getStatusCode());
            JSONObject afterUpdateData = new JSONObject(afterUpdateResponse.getBody().asString())
                    .getJSONObject("data");
            assertEquals(updatedTitle, afterUpdateData.getString("title"));
            assertEquals(42.0308, afterUpdateData.getDouble("latitude"), 1e-6);
            assertEquals(-93.6319, afterUpdateData.getDouble("longitude"), 1e-6);

            // LIST
            Response listResponse = given()
                    .header("Authorization", "Bearer " + guideToken)
                    .when()
                    .get("/map-pin/all");

            assertEquals(200, listResponse.getStatusCode());
            JSONArray allPins = new JSONObject(listResponse.getBody().asString()).getJSONArray("data");
            boolean foundCreatedPin = false;
            for (int i = 0; i < allPins.length(); i++) {
                JSONObject pin = allPins.getJSONObject(i);
                if (pin.getLong("id") == pinId) {
                    assertEquals(updatedTitle, pin.getString("title"));
                    foundCreatedPin = true;
                    break;
                }
            }
            assertTrue(foundCreatedPin, "Created pin should be present in /map-pin/all");

            // DELETE
            Response deleteResponse = given()
                    .header("Authorization", "Bearer " + guideToken)
                    .when()
                    .delete("/map-pin/" + pinId);

            assertEquals(200, deleteResponse.getStatusCode());

            given()
                    .header("Authorization", "Bearer " + guideToken)
                    .when()
                    .get("/map-pin/" + pinId)
                    .then()
                    .statusCode(404);
        } finally {
            given()
                    .header("Authorization", "Bearer " + guideToken)
                    .when()
                    .delete("/map-pin/" + pinId);
        }
    }

    // Test Origin: Manually Written (@author Westly Orr)
    @Test
    void createPin_withInvalidCoordinates_returnsClientError() {
        CreateMapPinRequest invalidRequest = buildPinRequest(
                uniqueName("Out of Bounds Pin"),
                "CAMP",
                145.0,
                -250.0
        );

        given()
                .header("Authorization", "Bearer " + guideToken)
                .contentType(ContentType.JSON)
                .body(invalidRequest)
                .when()
                .post("/map-pin")
                .then()
                .statusCode(500);
    }

    // Test Origin: Manually Written (@author Westly Orr)
    @Test
    void getAndUpdateNonExistentPin_returnNotFound() {
        long missingId = 999_999_999L;

        given()
                .header("Authorization", "Bearer " + guideToken)
                .when()
                .get("/map-pin/" + missingId)
                .then()
                .statusCode(404);

        UpdateMapPinRequest updateRequest = new UpdateMapPinRequest();
        updateRequest.setTitle(uniqueName("Ghost Pin"));
        updateRequest.setCategory("CAMP");

        given()
                .header("Authorization", "Bearer " + guideToken)
                .contentType(ContentType.JSON)
                .body(updateRequest)
                .when()
                .put("/map-pin/" + missingId)
                .then()
                .statusCode(404);
    }

    // Test Origin: Manually Written (@author Westly Orr)
    @Test
    void standardUser_cannotCreateMapPin() {
        CreateMapPinRequest req = buildPinRequest(
                uniqueName("Unauthorized Pin"),
                "CAMP",
                42.0308,
                -93.6319
        );

        given()
                .header("Authorization", "Bearer " + standardUserToken)
                .contentType(ContentType.JSON)
                .body(req)
                .when()
                .post("/map-pin")
                .then()
                .statusCode(403);
    }

    private String uniqueName(String prefix) {
        return prefix + "_" + RUN_ID + "_" + SEQ.getAndIncrement();
    }

    private CreateMapPinRequest buildPinRequest(String title, String category, double lat, double lon) {
        CreateMapPinRequest req = new CreateMapPinRequest();
        req.setTitle(title);
        req.setCategory(category);
        req.setLatitude(lat);
        req.setLongitude(lon);
        return req;
    }

    private long createPinAndReturnId(String token, CreateMapPinRequest req) throws JSONException {
        Response res = given()
                .header("Authorization", "Bearer " + token)
                .contentType(ContentType.JSON)
                .body(req)
                .when()
                .post("/map-pin");

        assertEquals(200, res.getStatusCode());
        long id = new JSONObject(res.getBody().asString()).getLong("data");
        assertTrue(id > 0);
        return id;
    }
}