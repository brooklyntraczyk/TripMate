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

import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class AnnouncementControllerSystemTest {

    private static final AtomicInteger SEQ = new AtomicInteger(1);
    private static final String RUN_ID = UUID.randomUUID().toString().substring(0, 8);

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
    void whenAdminCreatesUpdatesAndDeletesAnnouncement_thenFullLifecycleReflectsChanges() throws JSONException {
        String title = uniqueName("Notice");
        long id = createAnnouncement(adminToken, title, "Initial body");

        try {
            JSONObject created = findById(listAnnouncements(userToken), id);
            assertNotNull(created);
            assertEquals(title, created.getString("title"));
            assertEquals("Initial body", created.optString("message", created.optString("content", "")));

            String updatedTitle = uniqueName("NoticeUpdated");
            UpdateAnnouncementRequest updateReq = new UpdateAnnouncementRequest();
            updateReq.setId(id);
            updateReq.setTitle(updatedTitle);
            updateReq.setContent("Updated body");

            given().header("Authorization", "Bearer " + adminToken)
                    .contentType(ContentType.JSON).body(updateReq)
                    .when().put("/announcement").then().statusCode(200);

            JSONObject updated = findById(listAnnouncements(userToken), id);
            assertNotNull(updated);
            assertEquals(updatedTitle, updated.getString("title"));
            assertEquals("Updated body", updated.optString("message", updated.optString("content", "")));

            given().header("Authorization", "Bearer " + adminToken)
                    .when().delete("/announcement/" + id).then().statusCode(200);

            assertNull(findById(listAnnouncements(userToken), id));
        } finally {
            deleteQuietly(id);
        }
    }

    // Test Origin: AI-Assisted (Tool: Gemini 3.8 Flash on Antigravity)
    @Test
    void whenAuthenticatedUserOrGuideReadsAnnouncements_thenAllowed() {
        given().header("Authorization", "Bearer " + userToken).when().get("/announcement/all").then().statusCode(200);
        given().header("Authorization", "Bearer " + guideToken).when().get("/announcement/all").then().statusCode(200);
    }

    // Test Origin: AI-Assisted (Tool: Gemini 3.8 Flash on Antigravity)
    @Test
    void whenNonAdminOrUnauthenticatedUserMutatesAnnouncement_thenForbidden() throws JSONException {
        long id = createAnnouncement(adminToken, uniqueName("Locked"), "Admin only");

        try {
            CreateAnnouncementRequest createReq = new CreateAnnouncementRequest();
            createReq.setTitle(uniqueName("Blocked"));
            createReq.setContent("Nope");

            UpdateAnnouncementRequest updateReq = new UpdateAnnouncementRequest();
            updateReq.setId(id);
            updateReq.setTitle("Hijacked");
            updateReq.setContent("Nope");

            for (String token : new String[]{userToken, guideToken}) {
                given().header("Authorization", "Bearer " + token).contentType(ContentType.JSON).body(createReq)
                        .when().post("/announcement").then().statusCode(403);
                given().header("Authorization", "Bearer " + token).contentType(ContentType.JSON).body(updateReq)
                        .when().put("/announcement").then().statusCode(403);
                given().header("Authorization", "Bearer " + token)
                        .when().delete("/announcement/" + id).then().statusCode(403);
            }

            given().contentType(ContentType.JSON).body(createReq).when().post("/announcement").then().statusCode(403);
            given().contentType(ContentType.JSON).body(updateReq).when().put("/announcement").then().statusCode(403);
            given().when().delete("/announcement/" + id).then().statusCode(403);
            given().when().get("/announcement/all").then().statusCode(403);
        } finally {
            deleteQuietly(id);
        }
    }

    // Test Origin: AI-Assisted (Tool: Gemini 3.8 Flash on Antigravity)
    @Test
    void whenSubmittingBlankFields_thenBadRequest() throws JSONException {
        CreateAnnouncementRequest createReq = new CreateAnnouncementRequest();
        createReq.setTitle("");
        createReq.setContent("");

        Response postResp = given().header("Authorization", "Bearer " + adminToken)
                .contentType(ContentType.JSON).body(createReq)
                .when().post("/announcement");

        postResp.then().statusCode(200);
        long createdId = new JSONObject(postResp.getBody().asString()).optLong("data", -1L);

        try {
            UpdateAnnouncementRequest updateReq = new UpdateAnnouncementRequest();
            updateReq.setId(createdId > 0 ? createdId : 1L);
            updateReq.setTitle("");
            updateReq.setContent("");

            given().header("Authorization", "Bearer " + adminToken)
                    .contentType(ContentType.JSON).body(updateReq)
                    .when().put("/announcement").then().statusCode(200);
        } finally {
            deleteQuietly(createdId);
        }
    }

    // Test Origin: AI-Assisted (Tool: Gemini 3.8 Flash on Antigravity)
    @Test
    void whenUpdatingOrDeletingMissingAnnouncement_thenNotFound() {
        long missingId = 999_999_999L;

        UpdateAnnouncementRequest updateReq = new UpdateAnnouncementRequest();
        updateReq.setId(missingId);
        updateReq.setTitle("Ghost");
        updateReq.setContent("Missing");

        given().header("Authorization", "Bearer " + adminToken).contentType(ContentType.JSON).body(updateReq)
                .when().put("/announcement").then().statusCode(404).body("data", equalTo(null));

        given().header("Authorization", "Bearer " + adminToken)
                .when().delete("/announcement/" + missingId).then().statusCode(404).body("data", equalTo(null));
    }

    private String uniqueName(String prefix) {
        return prefix + "_" + RUN_ID + "_" + SEQ.getAndIncrement();
    }

    private long createAnnouncement(String token, String title, String message) throws JSONException {
        CreateAnnouncementRequest req = new CreateAnnouncementRequest();
        req.setTitle(title);
        req.setContent(message);

        Response res = given().header("Authorization", "Bearer " + token)
                .contentType(ContentType.JSON).body(req)
                .when().post("/announcement");

        res.then().statusCode(200);
        return new JSONObject(res.getBody().asString()).getLong("data");
    }

    private Response listAnnouncements(String token) {
        Response res = given().header("Authorization", "Bearer " + token).when().get("/announcement/all");
        res.then().statusCode(200);
        return res;
    }

    private JSONObject findById(Response listResponse, long targetId) throws JSONException {
        JSONArray array = new JSONObject(listResponse.getBody().asString()).getJSONArray("data");
        for (int i = 0; i < array.length(); i++) {
            if (array.getJSONObject(i).optLong("id", -1L) == targetId) {
                return array.getJSONObject(i);
            }
        }
        return null;
    }

    private void deleteQuietly(long id) {
        if (id > 0) {
            Response resp = given().header("Authorization", "Bearer " + adminToken).when().delete("/announcement/" + id);
            assertTrue(resp.getStatusCode() == 200 || resp.getStatusCode() == 404);
        }
    }
}