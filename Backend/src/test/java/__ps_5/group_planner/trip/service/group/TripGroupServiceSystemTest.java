package __ps_5.group_planner.trip.service.group;

import __ps_5.group_planner.account.repository.AccountRepository;
import __ps_5.group_planner.group.repository.TripGroupRepository;
import __ps_5.group_planner.group.request.CreateTripGroupRequest;
import __ps_5.group_planner.group.request.UpdateTripGroupRequest;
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
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class TripGroupServiceSystemTest {

    private static final AtomicInteger SEQ = new AtomicInteger(1);
    private static final String RUN_ID = UUID.randomUUID().toString().substring(0, 8);

    @Autowired
    private AccountRepository accountRepository;

    @Autowired
    private TripGroupRepository tripGroupRepository;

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
    void whenGroupIsCreated_thenOwnerIsAddedAsMemberAndGroupAppearsInAll() throws JSONException {
        String owner = uniqueName("svcGrpOwner");
        String token = jwtHelper.obtainJwt(owner);
        String inviteCode = "TGS-CR-" + RUN_ID + "-" + SEQ.getAndIncrement();
        String groupName = uniqueName("Sawtooth Crew");

        long groupId = createGroup(token, groupName, inviteCode);

        try {
            assertTrue(tripGroupRepository.findById(groupId).isPresent());

            Response accountsResp = given()
                    .header("Authorization", "Bearer " + token)
                    .when()
                    .get("/group/" + groupId + "/accounts");

            accountsResp.then().statusCode(200);
            JSONArray accounts = new JSONObject(accountsResp.getBody().asString()).getJSONArray("data");
            assertEquals(1, accounts.length());
            assertEquals(owner, accounts.getJSONObject(0).getString("username"));

            Response allResp = given()
                    .header("Authorization", "Bearer " + token)
                    .when()
                    .get("/group/all");

            allResp.then().statusCode(200);
            JSONObject listedGroup = findObjectById(
                    new JSONObject(allResp.getBody().asString()).getJSONArray("data"),
                    groupId
            );
            assertNotNull(listedGroup);
            assertEquals(groupName, listedGroup.getString("groupName"));
        } finally {
            deleteGroupQuietly(token, groupId);
        }
    }

    // Test Origin: AI-Assisted (Tool: Gemini 3.8 Flash on Antigravity)
    @Test
    void whenUpdatingGroupWithAnotherGroupsInviteCode_thenRejectedAndExistingCodePreserved() throws JSONException {
        String ownerA = uniqueName("svcCodeOwnerA");
        String ownerB = uniqueName("svcCodeOwnerB");
        String tokenA = jwtHelper.obtainJwt(ownerA);
        String tokenB = jwtHelper.obtainJwt(ownerB);

        String codeA = "TGS-A-" + RUN_ID + "-" + SEQ.getAndIncrement();
        String codeB = "TGS-B-" + RUN_ID + "-" + SEQ.getAndIncrement();

        long groupA = createGroup(tokenA, "Group Alpha", codeA);
        long groupB = createGroup(tokenB, "Group Beta", codeB);

        try {
            UpdateTripGroupRequest conflictReq = new UpdateTripGroupRequest();
            conflictReq.setInviteCode(codeB);

            Response conflictResp = given()
                    .header("Authorization", "Bearer " + tokenA)
                    .contentType(ContentType.JSON)
                    .body(conflictReq)
                    .when()
                    .put("/group/" + groupA);

            assertTrue(conflictResp.getStatusCode() == 400 || conflictResp.getStatusCode() == 409,
                    "Expected 400 or 409 for duplicate invite code, got " + conflictResp.getStatusCode() + ": " + conflictResp.getBody().asString());
            assertEquals(codeA, tripGroupRepository.findById(groupA).orElseThrow().getInviteCode());
        } finally {
            deleteGroupQuietly(tokenA, groupA);
            deleteGroupQuietly(tokenB, groupB);
        }
    }

    // Test Origin: AI-Assisted (Tool: Gemini 3.8 Flash on Antigravity)
    @Test
    void whenMemberJoinsTwiceOrThirdPartyTriesToRemove_thenDuplicateIsRejectedAndMembershipStaysConsistent() throws JSONException {
        String owner = uniqueName("svcDupOwner");
        String member = uniqueName("svcDupMember");
        String thirdParty = uniqueName("svcDupThird");

        String ownerToken = jwtHelper.obtainJwt(owner);
        String memberToken = jwtHelper.obtainJwt(member);
        String thirdPartyToken = jwtHelper.obtainJwt(thirdParty);
        String inviteCode = "TGS-DP-" + RUN_ID + "-" + SEQ.getAndIncrement();

        long groupId = createGroup(ownerToken, "Overlap Group", inviteCode);

        try {
            given()
                    .header("Authorization", "Bearer " + memberToken)
                    .when()
                    .patch("/group/join/" + inviteCode)
                    .then()
                    .statusCode(200);

            Response secondJoin = given()
                    .header("Authorization", "Bearer " + memberToken)
                    .when()
                    .patch("/group/join/" + inviteCode);

            assertTrue(secondJoin.getStatusCode() == 400 || secondJoin.getStatusCode() == 409,
                    "Expected 400 or 409 for duplicate join, got " + secondJoin.getStatusCode() + ": " + secondJoin.getBody().asString());

            given()
                    .header("Authorization", "Bearer " + thirdPartyToken)
                    .when()
                    .patch("/group/" + groupId + "/remove/" + member)
                    .then()
                    .statusCode(403);

            Response accountsResp = given()
                    .header("Authorization", "Bearer " + ownerToken)
                    .when()
                    .get("/group/" + groupId + "/accounts");
            accountsResp.then().statusCode(200);
            JSONArray accountsAfterDeniedRemove = new JSONObject(accountsResp.getBody().asString()).getJSONArray("data");
            assertEquals(2, accountsAfterDeniedRemove.length());
            assertTrue(containsUsername(accountsAfterDeniedRemove, owner));
            assertTrue(containsUsername(accountsAfterDeniedRemove, member));
        } finally {
            deleteGroupQuietly(ownerToken, groupId);
        }
    }

    // Test Origin: AI-Assisted (Tool: Gemini 3.8 Flash on Antigravity)
    @Test
    void whenMemberRemovesSelf_thenGroupMembershipIsRemovedWithoutDeletingGroup() throws JSONException {
        String owner = uniqueName("svcSelfOwner");
        String member = uniqueName("svcSelfMember");
        String ownerToken = jwtHelper.obtainJwt(owner);
        String memberToken = jwtHelper.obtainJwt(member);
        String inviteCode = "TGS-SL-" + RUN_ID + "-" + SEQ.getAndIncrement();

        long groupId = createGroup(ownerToken, "Self Leave Group", inviteCode);

        try {
            given()
                    .header("Authorization", "Bearer " + memberToken)
                    .when()
                    .patch("/group/join/" + inviteCode)
                    .then()
                    .statusCode(200);

            given()
                    .header("Authorization", "Bearer " + memberToken)
                    .when()
                    .patch("/group/" + groupId + "/remove/" + member)
                    .then()
                    .statusCode(200);

            assertTrue(tripGroupRepository.findById(groupId).isPresent());

            Response accountsResp = given()
                    .header("Authorization", "Bearer " + ownerToken)
                    .when()
                    .get("/group/" + groupId + "/accounts");
            accountsResp.then().statusCode(200);
            JSONArray remaining = new JSONObject(accountsResp.getBody().asString()).getJSONArray("data");
            assertEquals(1, remaining.length());
            assertEquals(owner, remaining.getJSONObject(0).getString("username"));

            Response myGroupsResp = given()
                    .header("Authorization", "Bearer " + memberToken)
                    .when()
                    .get("/group/my-groups");
            myGroupsResp.then().statusCode(200);
            assertNull(findObjectById(
                    new JSONObject(myGroupsResp.getBody().asString()).getJSONArray("data"),
                    groupId
            ));
        } finally {
            deleteGroupQuietly(ownerToken, groupId);
        }
    }

    private String uniqueName(String prefix) {
        return prefix + "_" + RUN_ID + "_" + SEQ.getAndIncrement();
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
        return new JSONObject(res.getBody().asString()).getLong("data");
    }

    private JSONObject findObjectById(JSONArray array, long targetId) throws JSONException {
        for (int i = 0; i < array.length(); i++) {
            JSONObject obj = array.getJSONObject(i);
            if (obj.optLong("id", -1L) == targetId) {
                return obj;
            }
        }
        return null;
    }

    private boolean containsUsername(JSONArray array, String username) throws JSONException {
        for (int i = 0; i < array.length(); i++) {
            if (username.equals(array.getJSONObject(i).optString("username", null))) {
                return true;
            }
        }
        return false;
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