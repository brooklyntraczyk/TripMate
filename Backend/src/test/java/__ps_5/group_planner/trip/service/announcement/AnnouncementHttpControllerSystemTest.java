package __ps_5.group_planner.trip.service.announcement;

import __ps_5.group_planner.account.enums.Role;
import __ps_5.group_planner.account.repository.AccountRepository;
import __ps_5.group_planner.annoucements.request.CreateAnnouncementRequest;
import __ps_5.group_planner.annoucements.request.UpdateAnnouncementRequest;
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
public class AnnouncementHttpControllerSystemTest {

    private static final AtomicInteger SEQ = new AtomicInteger(1);

    @Autowired
    private AccountRepository accountRepository;

    @LocalServerPort
    private int port;

    private String adminToken;
    private String userToken;
    private String guideToken;

    @BeforeEach
    void setUp() throws JSONException {
        RestAssured.baseURI = "http://localhost";
        RestAssured.port = port;
        JwtTestHelper jwtHelper = new JwtTestHelper(accountRepository);

        adminToken = jwtHelper.obtainJwtWithRole(uniqueName("annAdmin"), Role.ADMIN);
        userToken = jwtHelper.obtainJwtWithRole(uniqueName("annUser"), Role.USER);
        guideToken = jwtHelper.obtainJwtWithRole(uniqueName("annGuide"), Role.GUIDE);
    }

    // Test Origin: AI-Assisted (Tool: Gemini 3.8 Flash on Antigravity)
    @Test
    void whenAdminCreatesUpdatesAndDeletesAnnouncement_thenLifecyclePersistsAndCleansUp() throws JSONException {
        String initialTitle = uniqueName("Trail Maintenance");
        String updatedTitle = uniqueName("Trail Reopened");

        long announcementId = createAnnouncement(adminToken, initialTitle);

        try {
            Response listAfterCreate = given()
                    .header("Authorization", "Bearer " + userToken)
                    .when()
                    .get("/announcement/all");

            assertEquals(200, listAfterCreate.getStatusCode(), listAfterCreate.getBody().asString());
            assertTrue(containsAnnouncementId(listAfterCreate, announcementId));

            UpdateAnnouncementRequest updateReq = new UpdateAnnouncementRequest();
            updateReq.setId(announcementId);
            updateReq.setTitle(updatedTitle);
            updateReq.setContent("Upper ridge trail is open again");

            Response updateResp = given()
                    .header("Authorization", "Bearer " + adminToken)
                    .contentType(ContentType.JSON)
                    .body(updateReq)
                    .when()
                    .put("/announcement");

            assertEquals(200, updateResp.getStatusCode(), updateResp.getBody().asString());

            Response deleteResp = given()
                    .header("Authorization", "Bearer " + adminToken)
                    .when()
                    .delete("/announcement/" + announcementId);

            assertEquals(200, deleteResp.getStatusCode(), deleteResp.getBody().asString());

            Response listAfterDelete = given()
                    .header("Authorization", "Bearer " + userToken)
                    .when()
                    .get("/announcement/all");

            assertEquals(200, listAfterDelete.getStatusCode());
            assertFalse(containsAnnouncementId(listAfterDelete, announcementId));
        } finally {
            deleteAnnouncementQuietly(adminToken, announcementId);
        }
    }

    // Test Origin: AI-Assisted (Tool: Gemini 3.8 Flash on Antigravity)
    @Test
    void whenNonAdminAttemptsMutatingEndpoints_thenAccessIsDenied() {
        CreateAnnouncementRequest createReq = buildCreateRequest("Unauthorized Alert", "Should fail");
        UpdateAnnouncementRequest updateReq = new UpdateAnnouncementRequest();
        updateReq.setId(1L);
        updateReq.setTitle("Unauthorized Update");
        updateReq.setContent("Should fail");

        given()
                .header("Authorization", "Bearer " + userToken)
                .contentType(ContentType.JSON)
                .body(createReq)
                .when()
                .post("/announcement")
                .then()
                .statusCode(403);

        given()
                .header("Authorization", "Bearer " + guideToken)
                .contentType(ContentType.JSON)
                .body(createReq)
                .when()
                .post("/announcement")
                .then()
                .statusCode(403);

        given()
                .header("Authorization", "Bearer " + userToken)
                .contentType(ContentType.JSON)
                .body(updateReq)
                .when()
                .put("/announcement")
                .then()
                .statusCode(403);

        given()
                .header("Authorization", "Bearer " + userToken)
                .when()
                .delete("/announcement/1")
                .then()
                .statusCode(403);
    }

    // Test Origin: AI-Assisted (Tool: Gemini 3.8 Flash on Antigravity)
    @Test
    void whenUpdatingOrDeletingNonExistentAnnouncement_thenReturnsNotFound() {
        long missingId = 999_999_999L;

        UpdateAnnouncementRequest updateReq = new UpdateAnnouncementRequest();
        updateReq.setId(missingId);
        updateReq.setTitle("Missing Announcement");
        updateReq.setContent("Does not exist");

        given()
                .header("Authorization", "Bearer " + adminToken)
                .contentType(ContentType.JSON)
                .body(updateReq)
                .when()
                .put("/announcement")
                .then()
                .statusCode(404);

        given()
                .header("Authorization", "Bearer " + adminToken)
                .when()
                .delete("/announcement/" + missingId)
                .then()
                .statusCode(404);
    }

    // Test Origin: AI-Assisted (Tool: Gemini 3.8 Flash on Antigravity)
    @Test
    void whenUnauthenticatedRequestHitsAnnouncementEndpoints_thenRejected() {
        given()
                .when()
                .get("/announcement/all")
                .then()
                .statusCode(403);

        given()
                .contentType(ContentType.JSON)
                .body(buildCreateRequest("Anon", "Anon"))
                .when()
                .post("/announcement")
                .then()
                .statusCode(403);
    }

    private String uniqueName(String prefix) {
        return prefix + "_" + SEQ.getAndIncrement();
    }

    private CreateAnnouncementRequest buildCreateRequest(String title, String message) {
        CreateAnnouncementRequest req = new CreateAnnouncementRequest();
        req.setTitle(title);
        req.setContent(message);
        return req;
    }

    private long createAnnouncement(String token, String title) throws JSONException {
        Response res = given()
                .header("Authorization", "Bearer " + token)
                .contentType(ContentType.JSON)
                .body(buildCreateRequest(title, "Upper ridge trail closed"))
                .when()
                .post("/announcement");

        assertEquals(200, res.getStatusCode(), res.getBody().asString());
        long id = new JSONObject(res.getBody().asString()).getLong("data");
        assertTrue(id > 0);
        return id;
    }

    private boolean containsAnnouncementId(Response listResponse, long targetId) throws JSONException {
        JSONArray data = new JSONObject(listResponse.getBody().asString()).getJSONArray("data");
        for (int i = 0; i < data.length(); i++) {
            if (data.getJSONObject(i).optLong("id", -1L) == targetId) {
                return true;
            }
        }
        return false;
    }

    private void deleteAnnouncementQuietly(String token, long id) {
        if (id > 0) {
            given()
                    .header("Authorization", "Bearer " + token)
                    .when()
                    .delete("/announcement/" + id);
        }
    }
}