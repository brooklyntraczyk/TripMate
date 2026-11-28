package __ps_5.group_planner.trip.service.account;

import __ps_5.group_planner.account.entity.Account;
import __ps_5.group_planner.account.enums.Role;
import __ps_5.group_planner.account.repository.AccountRepository;
import __ps_5.group_planner.account.request.CreateAccountRequest;
import __ps_5.group_planner.account.request.UpdateAccountRequest;
import __ps_5.group_planner.group.request.CreateTripGroupRequest;
import __ps_5.group_planner.trip.request.CreateTripRequest;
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
public class AccountServiceIntegrationTest {

    private static final AtomicInteger SEQ = new AtomicInteger(1);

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
    void whenAccountIsCreatedViaRegistration_thenPasswordIsEncodedAndAccountIsPersisted() throws JSONException {
        String username = uniqueName("svcCreate");
        String rawPassword = JwtTestHelper.DEFAULT_PASSWORD;

        CreateAccountRequest request = new CreateAccountRequest();
        request.setUsername(username);
        request.setPassword(rawPassword);
        request.setEmail(username + "@example.com");
        request.setPhoneNumber("+15155552001");
        request.setRole(Role.USER);

        Response response = given()
                .contentType(ContentType.JSON)
                .body(request)
                .when()
                .post("/auth/register");

        assertEquals(200, response.getStatusCode(), response.getBody().asString());

        Account saved = accountRepository.findByUsername(username).orElseThrow();
        assertNotEquals(rawPassword, saved.getPassword());
        assertTrue(saved.getPassword().startsWith("$2"));
    }

    // Test Origin: AI-Assisted (Tool: Gemini 3.8 Flash on Antigravity)
    @Test
    void whenAccountIsUpdated_thenChangesPersistAndDtoReflectsUpdatedFields() throws JSONException {
        String username = uniqueName("svcUpdate");
        String token = jwtHelper.obtainJwt(username);

        UpdateAccountRequest updateRequest = new UpdateAccountRequest();
        updateRequest.setBioDescription("Updated via AccountService");
        updateRequest.setPhoneNumber("+15155552099");

        Response updateResponse = given()
                .header("Authorization", "Bearer " + token)
                .contentType(ContentType.JSON)
                .body(updateRequest)
                .when()
                .put("/account");

        assertEquals(200, updateResponse.getStatusCode(), updateResponse.getBody().asString());

        Account reloaded = accountRepository.findByUsername(username).orElseThrow();
        assertEquals("Updated via AccountService", reloaded.getBioDescription());
        assertEquals("+15155552099", reloaded.getPhoneNumber());

        Response getResponse = given()
                .header("Authorization", "Bearer " + token)
                .when()
                .get("/account");

        assertEquals(200, getResponse.getStatusCode());
        JSONObject data = new JSONObject(getResponse.getBody().asString()).getJSONObject("data");
        assertEquals(username, data.getString("username"));
        assertEquals("Updated via AccountService", data.getString("bioDescription"));
    }

    // Test Origin: AI-Assisted (Tool: Gemini 3.8 Flash on Antigravity)
    @Test
    void whenAccountRoleChanges_thenGetAccountRoleReturnsCurrentRole() throws JSONException {
        String username = uniqueName("svcRole");
        String token = jwtHelper.obtainJwtWithRole(username, Role.USER);

        Response initialResp = given()
                .header("Authorization", "Bearer " + token)
                .when()
                .get("/account/my-role");

        assertEquals(200, initialResp.getStatusCode());
        assertEquals("USER", new JSONObject(initialResp.getBody().asString()).getString("data"));

        Account account = accountRepository.findByUsername(username).orElseThrow();
        account.setRole(Role.GUIDE);
        accountRepository.save(account);

        Response updatedResp = given()
                .header("Authorization", "Bearer " + token)
                .when()
                .get("/account/my-role");

        assertEquals(200, updatedResp.getStatusCode());
        assertEquals("GUIDE", new JSONObject(updatedResp.getBody().asString()).getString("data"));
    }

    // Test Origin: AI-Assisted (Tool: Gemini 3.8 Flash on Antigravity)
    @Test
    void whenAccountBelongsToMultipleTripGroups_thenGetTripsForAccountReturnsAllGroupTrips() throws JSONException {
        String username = uniqueName("svcTrips");
        String token = jwtHelper.obtainJwt(username);

        String codeA = "GRP-A-" + SEQ.getAndIncrement();
        long groupA = createGroup(token, "Group Alpha", codeA);
        long tripA = createTrip(token, groupA, "Trip Alpha", "Denver, CO");

        String codeB = "GRP-B-" + SEQ.getAndIncrement();
        long groupB = createGroup(token, "Group Beta", codeB);
        long tripB = createTrip(token, groupB, "Trip Beta", "Moab, UT");

        Response tripsResponse = given()
                .header("Authorization", "Bearer " + token)
                .when()
                .get("/account/my-trips");

        assertEquals(200, tripsResponse.getStatusCode(), tripsResponse.getBody().asString());
        JSONArray trips = new JSONObject(tripsResponse.getBody().asString()).getJSONArray("data");
        assertEquals(2, trips.length());

        List<Long> returnedIds = List.of(
                trips.getJSONObject(0).getLong("id"),
                trips.getJSONObject(1).getLong("id")
        );
        assertTrue(returnedIds.contains(tripA));
        assertTrue(returnedIds.contains(tripB));
    }

    // Test Origin: AI-Assisted (Tool: Gemini 3.8 Flash on Antigravity)
    @Test
    void whenAccountIsDeletedById_thenRepositoryNoLongerContainsAccount() throws JSONException {
        String username = uniqueName("svcDeleteId");
        String token = jwtHelper.obtainJwt(username);
        Long accountId = accountRepository.findByUsername(username).orElseThrow().getId();

        Response deleteResponse = given()
                .header("Authorization", "Bearer " + token)
                .when()
                .delete("/account");

        assertEquals(200, deleteResponse.getStatusCode(), deleteResponse.getBody().asString());
        assertFalse(accountRepository.findById(accountId).isPresent());
        assertTrue(accountRepository.findByUsername(username).isEmpty());
    }

    // Test Origin: AI-Assisted (Tool: Gemini 3.8 Flash on Antigravity)
    @Test
    void whenAccountIsDeletedByUsername_thenAccountIsRemovedFromDatabase() throws JSONException {
        String adminUsername = uniqueName("svcDelAdmin");
        String adminToken = jwtHelper.obtainJwtWithRole(adminUsername, Role.ADMIN);

        Response deleteResponse = given()
                .header("Authorization", "Bearer " + adminToken)
                .when()
                .delete("/account/" + adminUsername);

        assertEquals(200, deleteResponse.getStatusCode(), deleteResponse.getBody().asString());
        assertTrue(accountRepository.findByUsername(adminUsername).isEmpty());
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
        req.setDates(List.of("2027-07-10", "2027-07-14"));
        req.setMaxPeople("6");
        req.setDescription("Service integration test trip");
        req.setIsPrivate("false");
        req.setActivities(List.of("Hiking"));

        Response res = given()
                .header("Authorization", "Bearer " + token)
                .contentType(ContentType.JSON)
                .body(req)
                .when()
                .post("/group/" + groupId + "/trip");

        assertEquals(200, res.getStatusCode(), res.getBody().asString());
        return new JSONObject(res.getBody().asString()).getLong("data");
    }
}