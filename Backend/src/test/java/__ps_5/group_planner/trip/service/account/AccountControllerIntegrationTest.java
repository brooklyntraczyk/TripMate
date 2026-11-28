package __ps_5.group_planner.trip.service.account;

import __ps_5.group_planner.account.entity.Account;
import __ps_5.group_planner.account.enums.Gender;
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

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import static io.restassured.RestAssured.given;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class AccountControllerIntegrationTest {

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
    void whenRegisterAndUpdateProfile_thenUntouchedFieldsPersistAndPasswordIsOmitted() throws JSONException {
        String username = uniqueName("profileUser");
        String email = username + "@example.com";
        String phone = "+15155551001";

        CreateAccountRequest registerRequest = new CreateAccountRequest();
        registerRequest.setUsername(username);
        registerRequest.setPassword(JwtTestHelper.DEFAULT_PASSWORD);
        registerRequest.setEmail(email);
        registerRequest.setPhoneNumber(phone);
        registerRequest.setRole(Role.USER);
        registerRequest.setGender(Gender.MALE);
        registerRequest.setDob("1999-05-14");
        registerRequest.setAge("27");
        registerRequest.setBioDescription("Initial hiker bio");
        registerRequest.setActivities(List.of("Hiking", "Camping"));

        Response registerResponse = given()
                .contentType(ContentType.JSON)
                .body(registerRequest)
                .when()
                .post("/auth/register");

        assertEquals(200, registerResponse.getStatusCode(), registerResponse.getBody().asString());
        String token = jwtHelper.extractToken(registerResponse);
        assertFalse(token.isEmpty());

        Response currentResponse = given()
                .header("Authorization", "Bearer " + token)
                .when()
                .get("/account");

        assertEquals(200, currentResponse.getStatusCode());
        JSONObject currentData = new JSONObject(currentResponse.getBody().asString()).getJSONObject("data");
        assertEquals(username, currentData.getString("username"));
        assertEquals(email, currentData.getString("email"));
        assertEquals("MALE", currentData.getString("gender"));
        assertEquals("27", currentData.getString("age"));
        assertFalse(currentData.has("password"));

        UpdateAccountRequest partialUpdate = new UpdateAccountRequest();
        partialUpdate.setBioDescription("Updated alpine explorer bio");

        Response updateResponse = given()
                .header("Authorization", "Bearer " + token)
                .contentType(ContentType.JSON)
                .body(partialUpdate)
                .when()
                .put("/account");

        assertEquals(200, updateResponse.getStatusCode(), updateResponse.getBody().asString());
        JSONObject updatedData = new JSONObject(updateResponse.getBody().asString()).getJSONObject("data");
        assertEquals("Updated alpine explorer bio", updatedData.getString("bioDescription"));
        assertEquals("MALE", updatedData.getString("gender"));
        assertEquals(email, updatedData.getString("email"));
        assertEquals(phone, updatedData.getString("phoneNumber"));

        Account persisted = accountRepository.findByUsername(username).orElseThrow();
        assertEquals("Updated alpine explorer bio", persisted.getBioDescription());
        assertEquals("1999-05-14", persisted.getDob());
    }

    // Test Origin: AI-Assisted (Tool: Gemini 3.8 Flash on Antigravity)
    @Test
    void whenUnauthenticatedOrInvalidToken_thenAccountEndpointsAreRejected() {
        given().when().get("/account").then().statusCode(403);
        given().when().get("/account/my-trips").then().statusCode(403);
        given().when().get("/account/my-role").then().statusCode(403);
        given().contentType(ContentType.JSON).body(new UpdateAccountRequest())
                .when().put("/account").then().statusCode(403);
        given().when().delete("/account").then().statusCode(403);

        given()
                .header("Authorization", "Bearer invalid.jwt.token")
                .when()
                .get("/account")
                .then()
                .statusCode(403);
    }

    // Test Origin: AI-Assisted (Tool: Gemini 3.8 Flash on Antigravity)
    @Test
    void whenStandardOrAdminUserReadsAnotherAccountByUsername_thenAccessIsDenied() throws JSONException {
        String userA = uniqueName("userA");
        String userB = uniqueName("userB");
        String adminUsername = uniqueName("adminUser");

        String tokenA = jwtHelper.obtainJwt(userA);
        jwtHelper.obtainJwt(userB);
        String adminToken = jwtHelper.obtainJwtWithRole(adminUsername, Role.ADMIN);

        Response userReadsOther = given()
                .header("Authorization", "Bearer " + tokenA)
                .when()
                .get("/account/" + userB);

        assertEquals(403, userReadsOther.getStatusCode());
        assertTrue(new JSONObject(userReadsOther.getBody().asString()).isNull("data"));

        Response adminReadsOther = given()
                .header("Authorization", "Bearer " + adminToken)
                .when()
                .get("/account/" + userA);

        assertEquals(403, adminReadsOther.getStatusCode());
        assertTrue(new JSONObject(adminReadsOther.getBody().asString()).isNull("data"));
    }

    // Test Origin: AI-Assisted (Tool: Gemini 3.8 Flash on Antigravity)
    @Test
    void whenMemberJoinsAndIsRemovedFromGroup_thenMyTripsReflectsMembership() throws JSONException {
        String memberUsername = uniqueName("member");
        String ownerUsername = uniqueName("owner");
        String outsiderUsername = uniqueName("outsider");

        String memberToken = jwtHelper.obtainJwt(memberUsername);
        String ownerToken = jwtHelper.obtainJwt(ownerUsername);
        String outsiderToken = jwtHelper.obtainJwt(outsiderUsername);

        String inviteOwned = "OWN-" + SEQ.getAndIncrement();
        long ownedGroupId = createGroup(memberToken, "Member Group", inviteOwned);
        long ownedTripId = createTripForGroup(memberToken, ownedGroupId, "Banff Ridge", "Banff, AB");

        String inviteShared = "SHR-" + SEQ.getAndIncrement();
        long sharedGroupId = createGroup(ownerToken, "Shared Group", inviteShared);
        long sharedTripId = createTripForGroup(ownerToken, sharedGroupId, "Zermatt Trek", "Zermatt, CH");

        String inviteOutsider = "OUT-" + SEQ.getAndIncrement();
        long outsiderGroupId = createGroup(outsiderToken, "Outsider Group", inviteOutsider);
        long outsiderTripId = createTripForGroup(outsiderToken, outsiderGroupId, "Secret Coast", "Big Sur, CA");

        given()
                .header("Authorization", "Bearer " + memberToken)
                .when()
                .patch("/group/join/" + inviteShared)
                .then()
                .statusCode(200);

        List<Long> joinedIds = extractTripIds(getMyTrips(memberToken));
        assertTrue(joinedIds.contains(ownedTripId));
        assertTrue(joinedIds.contains(sharedTripId));
        assertFalse(joinedIds.contains(outsiderTripId));

        given()
                .header("Authorization", "Bearer " + ownerToken)
                .when()
                .patch("/group/" + sharedGroupId + "/remove/" + memberUsername)
                .then()
                .statusCode(200);

        assertEquals(List.of(ownedTripId), extractTripIds(getMyTrips(memberToken)));
    }

    // Test Origin: AI-Assisted (Tool: Gemini 3.8 Flash on Antigravity)
    @Test
    void whenRoleChangesInDatabase_thenMyRoleUpdatesAccordingly() throws JSONException {
        String username = uniqueName("roleUser");
        String token = jwtHelper.obtainJwtWithRole(username, Role.USER);

        Response initialRole = given()
                .header("Authorization", "Bearer " + token)
                .when()
                .get("/account/my-role");

        assertEquals(200, initialRole.getStatusCode());
        assertEquals("USER", new JSONObject(initialRole.getBody().asString()).getString("data"));

        Account account = accountRepository.findByUsername(username).orElseThrow();
        account.setRole(Role.GUIDE);
        accountRepository.save(account);

        Response updatedRole = given()
                .header("Authorization", "Bearer " + token)
                .when()
                .get("/account/my-role");

        assertEquals(200, updatedRole.getStatusCode());
        assertEquals("GUIDE", new JSONObject(updatedRole.getBody().asString()).getString("data"));
    }

    // Test Origin: AI-Assisted (Tool: Gemini 3.8 Flash on Antigravity)
    @Test
    void whenInvalidPhoneOrEmailIsSubmitted_thenUpdateFailsAndAccountStaysIntact() throws JSONException {
        String user1 = uniqueName("valOne");
        String user2 = uniqueName("valTwo");

        String token1 = jwtHelper.obtainJwt(user1);
        jwtHelper.obtainJwt(user2);

        String originalEmail = user1 + "@example.com";
        String user2Email = user2 + "@example.com";

        UpdateAccountRequest validBoundary = new UpdateAccountRequest();
        validBoundary.setPhoneNumber("+123456789012345");
        given()
                .header("Authorization", "Bearer " + token1)
                .contentType(ContentType.JSON)
                .body(validBoundary)
                .when()
                .put("/account")
                .then()
                .statusCode(200);

        for (String badPhone : List.of("+1", "+0123456789", "+1234567890123456", "515-555-0199")) {
            UpdateAccountRequest badReq = new UpdateAccountRequest();
            badReq.setPhoneNumber(badPhone);

            Response badResp = given()
                    .header("Authorization", "Bearer " + token1)
                    .contentType(ContentType.JSON)
                    .body(badReq)
                    .when()
                    .put("/account");

            assertEquals(400, badResp.getStatusCode());
        }

        UpdateAccountRequest duplicateEmail = new UpdateAccountRequest();
        duplicateEmail.setEmail(user2Email);
        assertTrue(given()
                .header("Authorization", "Bearer " + token1)
                .contentType(ContentType.JSON)
                .body(duplicateEmail)
                .when()
                .put("/account")
                .getStatusCode() >= 400);

        Account dbUser = accountRepository.findByUsername(user1).orElseThrow();
        assertEquals("+123456789012345", dbUser.getPhoneNumber());
        assertEquals(originalEmail, dbUser.getEmail());
    }

    // Test Origin: AI-Assisted (Tool: Gemini 3.8 Flash on Antigravity)
    @Test
    void whenDeletingAccountByUsername_thenOnlySelfAdminCanDeleteAndLoginIsRevoked() throws JSONException {
        String regularUser = uniqueName("delUser");
        String adminA = uniqueName("delAdminA");
        String adminB = uniqueName("delAdminB");

        String userToken = jwtHelper.obtainJwtWithRole(regularUser, Role.USER);
        String adminAToken = jwtHelper.obtainJwtWithRole(adminA, Role.ADMIN);
        String adminBToken = jwtHelper.obtainJwtWithRole(adminB, Role.ADMIN);

        given()
                .header("Authorization", "Bearer " + userToken)
                .when()
                .delete("/account/" + regularUser)
                .then()
                .statusCode(403);

        given()
                .header("Authorization", "Bearer " + adminAToken)
                .when()
                .delete("/account/" + adminB)
                .then()
                .statusCode(403);

        assertTrue(accountRepository.findByUsername(adminB).isPresent());
        assertEquals(200, given().header("Authorization", "Bearer " + adminBToken).when().get("/account").getStatusCode());

        given()
                .header("Authorization", "Bearer " + adminAToken)
                .when()
                .delete("/account/" + adminA)
                .then()
                .statusCode(200);

        assertTrue(accountRepository.findByUsername(adminA).isEmpty());
        assertEquals(401, jwtHelper.postLogin(adminA, JwtTestHelper.DEFAULT_PASSWORD).getStatusCode());
    }

    // Test Origin: AI-Assisted (Tool: Gemini 3.8 Flash on Antigravity)
    @Test
    void whenCurrentAccountIsDeleted_thenGroupMembershipIsCleanedUpAndUsernameCanReRegister() throws JSONException {
        String hostUsername = uniqueName("host");
        String targetUsername = uniqueName("selfDel");

        String hostToken = jwtHelper.obtainJwt(hostUsername);
        String targetToken = jwtHelper.obtainJwt(targetUsername);
        long oldId = accountRepository.findByUsername(targetUsername).orElseThrow().getId();

        String inviteCode = "INV-" + SEQ.getAndIncrement();
        long groupId = createGroup(hostToken, "Cleanup Group", inviteCode);

        given()
                .header("Authorization", "Bearer " + targetToken)
                .when()
                .patch("/group/join/" + inviteCode)
                .then()
                .statusCode(200);

        given()
                .header("Authorization", "Bearer " + targetToken)
                .when()
                .delete("/account")
                .then()
                .statusCode(200);

        assertTrue(accountRepository.findByUsername(targetUsername).isEmpty());

        Response membersAfterDelete = given()
                .header("Authorization", "Bearer " + hostToken)
                .when()
                .get("/group/" + groupId + "/accounts");
        assertEquals(200, membersAfterDelete.getStatusCode());
        JSONArray remaining = new JSONObject(membersAfterDelete.getBody().asString()).getJSONArray("data");
        assertEquals(1, remaining.length());
        assertEquals(hostUsername, remaining.getJSONObject(0).getString("username"));

        String newToken = jwtHelper.obtainJwt(targetUsername);
        JSONObject reRegistered = new JSONObject(
                given().header("Authorization", "Bearer " + newToken).when().get("/account").getBody().asString()
        ).getJSONObject("data");
        assertNotEquals(oldId, reRegistered.getLong("id"));
        assertEquals(targetUsername, reRegistered.getString("username"));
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

    private long createTripForGroup(String token, long groupId, String tripName, String location) throws JSONException {
        CreateTripRequest req = new CreateTripRequest();
        req.setTripName(tripName);
        req.setLocation(location);
        req.setDates(List.of("2027-06-01", "2027-06-05"));
        req.setMaxPeople("8");
        req.setDescription("Alpine itinerary");
        req.setIsPrivate("false");
        req.setActivities(List.of("Hiking", "Photography"));

        Response res = given()
                .header("Authorization", "Bearer " + token)
                .contentType(ContentType.JSON)
                .body(req)
                .when()
                .post("/group/" + groupId + "/trip");

        assertEquals(200, res.getStatusCode(), res.getBody().asString());
        return new JSONObject(res.getBody().asString()).getLong("data");
    }

    private Response getMyTrips(String token) {
        Response res = given()
                .header("Authorization", "Bearer " + token)
                .when()
                .get("/account/my-trips");
        assertEquals(200, res.getStatusCode(), res.getBody().asString());
        return res;
    }

    private List<Long> extractTripIds(Response tripsResponse) throws JSONException {
        JSONArray array = new JSONObject(tripsResponse.getBody().asString()).getJSONArray("data");
        List<Long> ids = new ArrayList<>();
        for (int i = 0; i < array.length(); i++) {
            ids.add(array.getJSONObject(i).getLong("id"));
        }
        return ids;
    }
}