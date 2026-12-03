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
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class AccountServiceSystemTest {

    private static final AtomicInteger SEQ = new AtomicInteger(1);
    private static final String RUN_ID = UUID.randomUUID().toString().substring(0, 8);

    @Autowired
    private AccountRepository accountRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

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
    void whenAccountIsCreatedViaRegistration_thenPasswordMatchesEncodedHashAndAccountIsPersisted() {
        String username = uniqueName("svcCreate");
        String rawPassword = JwtTestHelper.DEFAULT_PASSWORD;

        CreateAccountRequest request = new CreateAccountRequest();
        request.setUsername(username);
        request.setPassword(rawPassword);
        request.setEmail(username + "@example.com");
        request.setPhoneNumber("+15155552001");
        request.setRole(Role.USER);

        given()
                .contentType(ContentType.JSON)
                .body(request)
                .when()
                .post("/auth/register")
                .then()
                .statusCode(200);

        Account saved = accountRepository.findByUsername(username).orElseThrow();
        assertNotEquals(rawPassword, saved.getPassword());
        assertTrue(passwordEncoder.matches(rawPassword, saved.getPassword()));
    }

    // Test Origin: AI-Assisted (Tool: Gemini 3.8 Flash on Antigravity)
    @Test
    void whenAccountIsUpdated_thenChangesPersistAndDtoReflectsUpdatedFields() throws JSONException {
        String username = uniqueName("svcUpdate");
        String token = jwtHelper.obtainJwt(username);

        UpdateAccountRequest updateRequest = new UpdateAccountRequest();
        updateRequest.setBioDescription("Updated via AccountService");
        updateRequest.setPhoneNumber("+15155552099");

        given()
                .header("Authorization", "Bearer " + token)
                .contentType(ContentType.JSON)
                .body(updateRequest)
                .when()
                .put("/account")
                .then()
                .statusCode(200);

        Account reloaded = accountRepository.findByUsername(username).orElseThrow();
        assertEquals("Updated via AccountService", reloaded.getBioDescription());
        assertEquals("+15155552099", reloaded.getPhoneNumber());

        given()
                .header("Authorization", "Bearer " + token)
                .when()
                .get("/account")
                .then()
                .statusCode(200)
                .body("data.username", equalTo(username))
                .body("data.bioDescription", equalTo("Updated via AccountService"));
    }

    // Test Origin: AI-Assisted (Tool: Gemini 3.8 Flash on Antigravity)
    @Test
    void whenAccountBelongsToMultipleTripGroups_thenGetTripsForAccountIncludesAllGroupTrips() throws JSONException {
        String username = uniqueName("svcTrips");
        String token = jwtHelper.obtainJwt(username);

        String codeA = "GRP-A-" + RUN_ID + "-" + SEQ.getAndIncrement();
        long groupA = createGroup(token, "Group Alpha", codeA);
        long tripA = createTrip(token, groupA, "Trip Alpha", "Denver, CO");

        String codeB = "GRP-B-" + RUN_ID + "-" + SEQ.getAndIncrement();
        long groupB = createGroup(token, "Group Beta", codeB);
        long tripB = createTrip(token, groupB, "Trip Beta", "Moab, UT");

        Response tripsResponse = given()
                .header("Authorization", "Bearer " + token)
                .when()
                .get("/account/my-trips");

        tripsResponse.then().statusCode(200);
        JSONArray trips = jsonBody(tripsResponse).getJSONArray("data");

        Set<Long> returnedIds = new HashSet<>();
        for (int i = 0; i < trips.length(); i++) {
            returnedIds.add(trips.getJSONObject(i).getLong("id"));
        }
        assertTrue(returnedIds.containsAll(Set.of(tripA, tripB)));
    }

    // Test Origin: AI-Assisted (Tool: Gemini 3.8 Flash on Antigravity)
    @Test
    void whenAccountIsDeleted_thenRepositoryRemovesAccountAndTokenIsRejected() throws JSONException {
        String username = uniqueName("svcDeleteId");
        String token = jwtHelper.obtainJwt(username);
        Long accountId = accountRepository.findByUsername(username).orElseThrow().getId();

        given()
                .header("Authorization", "Bearer " + token)
                .when()
                .delete("/account")
                .then()
                .statusCode(200);

        assertFalse(accountRepository.findById(accountId).isPresent());
        assertTrue(accountRepository.findByUsername(username).isEmpty());

        Response postDeleteGet = given()
                .header("Authorization", "Bearer " + token)
                .when()
                .get("/account");
        assertTrue(postDeleteGet.getStatusCode() == 401 || postDeleteGet.getStatusCode() == 403);
    }

    private String uniqueName(String prefix) {
        return prefix + "_" + RUN_ID + "_" + SEQ.getAndIncrement();
    }

    private JSONObject jsonBody(Response response) throws JSONException {
        return new JSONObject(response.getBody().asString());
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
        return jsonBody(res).getLong("data");
    }

    private long createTrip(String token, long groupId, String tripName, String location) throws JSONException {
        String startDate = LocalDate.now().plusMonths(6).toString();
        String endDate = LocalDate.now().plusMonths(6).plusDays(4).toString();

        CreateTripRequest req = new CreateTripRequest();
        req.setTripName(tripName);
        req.setLocation(location);
        req.setDates(List.of(startDate, endDate));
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

        res.then().statusCode(200);
        return jsonBody(res).getLong("data");
    }
}