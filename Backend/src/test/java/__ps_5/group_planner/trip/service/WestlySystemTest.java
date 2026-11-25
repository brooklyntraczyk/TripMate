package __ps_5.group_planner.trip.service;

import __ps_5.group_planner.account.entity.Account;
import __ps_5.group_planner.account.enums.Role;
import __ps_5.group_planner.account.repository.AccountRepository;
import __ps_5.group_planner.account.request.AccountLoginRequest;
import __ps_5.group_planner.account.request.CreateAccountRequest;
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

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class WestlySystemTest {

    @Autowired
    private AccountRepository accountRepository;

    @LocalServerPort
    private int port;

    private String guideToken;
    private String otherGuideToken;
    private String standardUserToken;

    @BeforeEach
    void setUp() throws JSONException {
        io.restassured.RestAssured.baseURI = "http://localhost";
        io.restassured.RestAssured.port = port;

        guideToken = obtainJwtFor("guideUser", "Password123!");
        otherGuideToken = obtainJwtFor("otherGuideUser", "Password123!");
        standardUserToken = obtainJwtFor("regularUser", "Password123!");
    }

    @Test
    void mapPinCrudlLifecycleTest() throws JSONException {
        CreateMapPinRequest createRequest = buildPinRequest(
                "Campground",
                "CAMP",
                42.0308,
                -93.6319
        );

        // CREATE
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
            assertEquals("Campground", readData.getString("title"));
            assertEquals("CAMP", readData.getString("category"));
            assertEquals(42.0308, readData.getDouble("latitude"), 1e-6);
            assertEquals(-93.6319, readData.getDouble("longitude"), 1e-6);

            // UPDATE
            UpdateMapPinRequest updateRequest = new UpdateMapPinRequest();
            updateRequest.setTitle("Updated Campground");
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
            assertEquals("Updated Campground", afterUpdateData.getString("title"));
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
                    assertEquals("Updated Campground", pin.getString("title"));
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
            deletePinQuietly(guideToken, pinId);
        }
    }

    @Test
    void createPin_withInvalidCoordinates_returnsClientError() throws JSONException {
        CreateMapPinRequest invalidRequest = buildPinRequest(
                "Out of Bounds Pin",
                "CAMP",
                145.0,
                -250.0
        );

        Response res = given()
                .header("Authorization", "Bearer " + guideToken)
                .contentType(ContentType.JSON)
                .body(invalidRequest)
                .when()
                .post("/map-pin");

        try {
            res.then().statusCode(anyOf(is(400), is(422)));
        } finally {
            if (res.getStatusCode() == 200) {
                long createdId = new JSONObject(res.getBody().asString()).optLong("data", -1L);
                if (createdId > 0) {
                    deletePinQuietly(guideToken, createdId);
                }
            }
        }
    }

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
        updateRequest.setTitle("Ghost Pin");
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

    private void deletePinQuietly(String token, long id) {
        given()
                .header("Authorization", "Bearer " + token)
                .when()
                .delete("/map-pin/" + id);
    }

    private String obtainJwtFor(String username, String password) throws JSONException {
        AccountLoginRequest loginRequest = new AccountLoginRequest();
        loginRequest.setUsername(username);
        loginRequest.setPassword(password);

        boolean shouldBeGuide = username.equals("guideUser") || username.equals("otherGuideUser");

        Response loginResponse = given()
                .contentType(ContentType.JSON)
                .body(loginRequest)
                .when()
                .post("/auth/login");

        String existingToken = extractToken(loginResponse);
        if (!existingToken.isEmpty()) {
            if (shouldBeGuide) {
                return ensureGuideRoleAndLogin(username, loginRequest, existingToken);
            }
            return existingToken;
        }

        CreateAccountRequest registerRequest = new CreateAccountRequest();
        registerRequest.setUsername(username);
        registerRequest.setPassword(password);
        registerRequest.setEmail(username + "@example.com");

        String suffix = String.format("%04d", Math.abs(username.hashCode()) % 10000);
        registerRequest.setPhoneNumber("+1515555" + suffix);

        Response registerResponse = given()
                .contentType(ContentType.JSON)
                .body(registerRequest)
                .when()
                .post("/auth/register");

        assertTrue(
                registerResponse.getStatusCode() == 200 || registerResponse.getStatusCode() == 409,
                "Expected 200 or 409 from /auth/register, got " + registerResponse.getStatusCode()
                        + " with body: " + registerResponse.getBody().asString()
        );

        if (shouldBeGuide) {
            return ensureGuideRoleAndLogin(username, loginRequest, extractToken(registerResponse));
        }

        String token = extractToken(registerResponse);
        if (!token.isEmpty()) {
            return token;
        }

        Response retryLogin = given()
                .contentType(ContentType.JSON)
                .body(loginRequest)
                .when()
                .post("/auth/login");

        assertEquals(200, retryLogin.getStatusCode(), "Login failed: " + retryLogin.getBody().asString());
        token = extractToken(retryLogin);
        assertFalse(token.isEmpty(), "Could not extract JWT token from response");
        return token;
    }

    private String ensureGuideRoleAndLogin(String username, AccountLoginRequest loginRequest, String currentToken)
            throws JSONException {
        Account account = accountRepository.findByUsername(username)
                .orElseThrow(() -> new AssertionError("Account not found: " + username));

        account.setRole(Role.GUIDE);
        accountRepository.save(account);

        Response guideLoginResponse = given()
                .contentType(ContentType.JSON)
                .body(loginRequest)
                .when()
                .post("/auth/login");

        assertEquals(200, guideLoginResponse.getStatusCode(),
                "Guide login failed: " + guideLoginResponse.getBody().asString());

        String token = extractToken(guideLoginResponse);
        return token.isEmpty() ? currentToken : token;
    }

    private String extractToken(Response response) throws JSONException {
        if (response.getStatusCode() != 200) {
            return "";
        }
        JSONObject root = new JSONObject(response.getBody().asString());
        JSONObject data = root.optJSONObject("data");
        if (data == null) {
            return "";
        }
        String token = data.optString("token", "");
        if (token.isEmpty()) {
            token = data.optString("accessToken", data.optString("jwt", ""));
        }
        return token;
    }
}