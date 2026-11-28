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

import java.util.concurrent.atomic.AtomicInteger;

import static io.restassured.RestAssured.given;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class TripGroupServiceIntegrationTest {

    private static final AtomicInteger SEQ = new AtomicInteger(1);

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
    void whenGroupIsCreated_thenOwnerIsAddedAsMemberAndAppearsInUserAndAllGroups() throws JSONException {
        String owner = uniqueName("svcGrpOwner");
        String ownerToken = jwtHelper.obtainJwt(owner);
        String inviteCode = "SVC-CR-" + SEQ.getAndIncrement();

        long groupId = createGroup(ownerToken, "Sawtooth Crew", inviteCode);

        try {
            assertTrue(tripGroupRepository.findById(groupId).isPresent());

            Response accountsResp = given()
                    .header("Authorization", "Bearer " + ownerToken)
                    .when()
                    .get("/group/" + groupId + "/accounts");

            assertEquals(200, accountsResp.getStatusCode());
            JSONArray accounts = new JSONObject(accountsResp.getBody().asString()).getJSONArray("data");
            assertEquals(1, accounts.length());
            assertEquals(owner, accounts.getJSONObject(0).getString("username"));

            Response myGroupsResp = given()
                    .header("Authorization", "Bearer " + ownerToken)
                    .when()
                    .get("/group/my-groups");

            assertEquals(200, myGroupsResp.getStatusCode());
            assertTrue(containsId(new JSONObject(myGroupsResp.getBody().asString()).getJSONArray("data"), groupId));

            Response allGroupsResp = given()
                    .header("Authorization", "Bearer " + ownerToken)
                    .when()
                    .get("/group/all");

            assertEquals(200, allGroupsResp.getStatusCode());
            assertTrue(containsId(new JSONObject(allGroupsResp.getBody().asString()).getJSONArray("data"), groupId));
        } finally {
            deleteGroupQuietly(ownerToken, groupId);
        }
    }

    // Test Origin: AI-Assisted (Tool: Gemini 3.8 Flash on Antigravity)
    @Test
    void whenUpdatingGroupWithAnotherGroupsInviteCode_thenRejectedAndExistingCodePreserved() throws JSONException {
        String ownerA = uniqueName("invOwnerA");
        String ownerB = uniqueName("invOwnerB");
        String tokenA = jwtHelper.obtainJwt(ownerA);
        String tokenB = jwtHelper.obtainJwt(ownerB);

        String codeA = "CODE-A-" + SEQ.getAndIncrement();
        String codeB = "CODE-B-" + SEQ.getAndIncrement();

        long groupA = createGroup(tokenA, "Group A", codeA);
        long groupB = createGroup(tokenB, "Group B", codeB);

        try {
            UpdateTripGroupRequest conflictReq = new UpdateTripGroupRequest();
            conflictReq.setInviteCode(codeB);

            Response conflictResp = given()
                    .header("Authorization", "Bearer " + tokenA)
                    .contentType(ContentType.JSON)
                    .body(conflictReq)
                    .when()
                    .put("/group/" + groupA);

            assertEquals(400, conflictResp.getStatusCode(), conflictResp.getBody().asString());
            assertEquals(codeA, tripGroupRepository.findById(groupA).orElseThrow().getInviteCode());
        } finally {
            deleteGroupQuietly(tokenA, groupA);
            deleteGroupQuietly(tokenB, groupB);
        }
    }

    // Test Origin: AI-Assisted (Tool: Gemini 3.8 Flash on Antigravity)
    @Test
    void whenMemberJoinsTwiceOrThirdPartyTriesToRemove_thenDuplicateIsRejectedAndMembershipStaysConsistent()
            throws JSONException {
        String owner = uniqueName("memOwner");
        String member = uniqueName("memJoiner");
        String bystander = uniqueName("memBystander");

        String ownerToken = jwtHelper.obtainJwt(owner);
        String memberToken = jwtHelper.obtainJwt(member);
        String bystanderToken = jwtHelper.obtainJwt(bystander);
        String inviteCode = "MEM-" + SEQ.getAndIncrement();

        long groupId = createGroup(ownerToken, "Bitterroot Group", inviteCode);

        try {
            given()
                    .header("Authorization", "Bearer " + memberToken)
                    .when()
                    .patch("/group/join/" + inviteCode)
                    .then()
                    .statusCode(200);

            Response duplicateJoinResp = given()
                    .header("Authorization", "Bearer " + memberToken)
                    .when()
                    .patch("/group/join/" + inviteCode);

            assertEquals(400, duplicateJoinResp.getStatusCode(), duplicateJoinResp.getBody().asString());

            given()
                    .header("Authorization", "Bearer " + bystanderToken)
                    .when()
                    .patch("/group/" + groupId + "/remove/" + member)
                    .then()
                    .statusCode(403);

            JSONArray accountsAfterDeniedRemove = new JSONObject(
                    given().header("Authorization", "Bearer " + ownerToken)
                            .when().get("/group/" + groupId + "/accounts").getBody().asString()
            ).getJSONArray("data");
            assertEquals(2, accountsAfterDeniedRemove.length());
        } finally {
            deleteGroupQuietly(ownerToken, groupId);
        }
    }

    // Test Origin: AI-Assisted (Tool: Gemini 3.8 Flash on Antigravity)
    @Test
    void whenMemberRemovesSelf_thenGroupMembershipIsRemovedWithoutDeletingGroup() throws JSONException {
        String owner = uniqueName("selfRemOwner");
        String member = uniqueName("selfRemMember");
        String ownerToken = jwtHelper.obtainJwt(owner);
        String memberToken = jwtHelper.obtainJwt(member);
        String inviteCode = "SELF-" + SEQ.getAndIncrement();

        long groupId = createGroup(ownerToken, "Tetons Group", inviteCode);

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
            JSONArray remaining = new JSONObject(
                    given().header("Authorization", "Bearer " + ownerToken)
                            .when().get("/group/" + groupId + "/accounts").getBody().asString()
            ).getJSONArray("data");
            assertEquals(1, remaining.length());
            assertEquals(owner, remaining.getJSONObject(0).getString("username"));
        } finally {
            deleteGroupQuietly(ownerToken, groupId);
        }
    }

    // Test Origin: AI-Assisted (Tool: Gemini 3.8 Flash on Antigravity)
    @Test
    void whenOwnerDeletesGroup_thenGroupIsRemovedFromRepository() throws JSONException {
        String owner = uniqueName("delGrpOwner");
        String ownerToken = jwtHelper.obtainJwt(owner);
        String inviteCode = "DEL-" + SEQ.getAndIncrement();

        long groupId = createGroup(ownerToken, "Disposable Group", inviteCode);

        Response deleteResp = given()
                .header("Authorization", "Bearer " + ownerToken)
                .when()
                .delete("/group/" + groupId);

        assertEquals(200, deleteResp.getStatusCode(), deleteResp.getBody().asString());
        assertFalse(tripGroupRepository.findById(groupId).isPresent());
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

    private boolean containsId(JSONArray array, long targetId) throws JSONException {
        for (int i = 0; i < array.length(); i++) {
            if (array.getJSONObject(i).optLong("id", -1L) == targetId) {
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