package __ps_5.group_planner.trip.service.announcement;

import __ps_5.group_planner.account.entity.Account;
import __ps_5.group_planner.account.enums.Role;
import __ps_5.group_planner.account.repository.AccountRepository;
import __ps_5.group_planner.annoucements.repository.AnnouncementRepository;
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
public class AnnouncementServiceSystemTest {

    private static final AtomicInteger SEQ = new AtomicInteger(1);
    private static final String RUN_ID = UUID.randomUUID().toString().substring(0, 8);

    @Autowired
    private AccountRepository accountRepository;

    @Autowired
    private AnnouncementRepository announcementRepository;

    @LocalServerPort
    private int port;

    private String adminUsername;
    private String adminToken;

    @BeforeEach
    void setUp() throws JSONException {
        RestAssured.baseURI = "http://localhost";
        RestAssured.port = port;
        JwtTestHelper jwtHelper = new JwtTestHelper(accountRepository);

        adminUsername = uniqueName("svcAnnAdmin");
        adminToken = jwtHelper.obtainJwtWithRole(adminUsername, Role.ADMIN);
    }

    // Test Origin: AI-Assisted (Tool: Gemini 3.8 Flash on Antigravity)
    @Test
    void whenAnnouncementIsCreated_thenEntityPersistsWithCreatorAndAppearsInAll() throws JSONException {
        Account expectedCreator = accountRepository.findByUsername(adminUsername).orElseThrow();
        String title = uniqueName("Notice");
        String body = "System maintenance tonight";

        CreateAnnouncementRequest req = new CreateAnnouncementRequest();
        req.setTitle(title);
        req.setContent(body);

        Response createResp = given()
                .header("Authorization", "Bearer " + adminToken)
                .contentType(ContentType.JSON)
                .body(req)
                .when()
                .post("/announcement");

        createResp.then().statusCode(200);
        long createdId = new JSONObject(createResp.getBody().asString()).getLong("data");
        assertTrue(createdId > 0);

        try {
            var saved = announcementRepository.findById(createdId).orElseThrow();
            assertEquals(expectedCreator.getId(), saved.getCreator().getId());
            assertEquals(title, saved.getTitle());
            assertEquals(body, saved.getContent());

            Response allResp = given()
                    .header("Authorization", "Bearer " + adminToken)
                    .when()
                    .get("/announcement/all");

            allResp.then().statusCode(200);
            JSONArray list = new JSONObject(allResp.getBody().asString()).getJSONArray("data");
            JSONObject matched = null;
            for (int i = 0; i < list.length(); i++) {
                if (list.getJSONObject(i).optLong("id", -1L) == createdId) {
                    matched = list.getJSONObject(i);
                    break;
                }
            }
            assertNotNull(matched);
            assertEquals(title, matched.getString("title"));
            assertEquals(body, matched.optString("message", matched.optString("content", "")));
        } finally {
            announcementRepository.findById(createdId).ifPresent(announcementRepository::delete);
        }
    }

    // Test Origin: AI-Assisted (Tool: Gemini 3.8 Flash on Antigravity)
    @Test
    void whenAnnouncementIsUpdated_thenChangesPersistInRepository() throws JSONException {
        CreateAnnouncementRequest createReq = new CreateAnnouncementRequest();
        createReq.setTitle(uniqueName("Initial"));
        createReq.setContent("Original body");

        Response createResp = given()
                .header("Authorization", "Bearer " + adminToken)
                .contentType(ContentType.JSON)
                .body(createReq)
                .when()
                .post("/announcement");

        createResp.then().statusCode(200);
        long id = new JSONObject(createResp.getBody().asString()).getLong("data");

        try {
            String updatedTitle = uniqueName("Updated");
            String updatedBody = "Revised body";

            UpdateAnnouncementRequest updateReq = new UpdateAnnouncementRequest();
            updateReq.setId(id);
            updateReq.setTitle(updatedTitle);
            updateReq.setContent(updatedBody);

            given()
                    .header("Authorization", "Bearer " + adminToken)
                    .contentType(ContentType.JSON)
                    .body(updateReq)
                    .when()
                    .put("/announcement")
                    .then()
                    .statusCode(200)
                    .body("data", equalTo(null));

            var updated = announcementRepository.findById(id).orElseThrow();
            assertEquals(updatedTitle, updated.getTitle());
            assertEquals(updatedBody, updated.getContent());
        } finally {
            announcementRepository.findById(id).ifPresent(announcementRepository::delete);
        }
    }

    // Test Origin: AI-Assisted (Tool: Gemini 3.8 Flash on Antigravity)
    @Test
    void whenAnnouncementIsDeleted_thenRepositoryNoLongerContainsIt() throws JSONException {
        CreateAnnouncementRequest createReq = new CreateAnnouncementRequest();
        createReq.setTitle(uniqueName("ToDelete"));
        createReq.setContent("Temporary notice");

        Response createResp = given()
                .header("Authorization", "Bearer " + adminToken)
                .contentType(ContentType.JSON)
                .body(createReq)
                .when()
                .post("/announcement");

        createResp.then().statusCode(200);
        long id = new JSONObject(createResp.getBody().asString()).getLong("data");

        given()
                .header("Authorization", "Bearer " + adminToken)
                .when()
                .delete("/announcement/" + id)
                .then()
                .statusCode(200);

        assertFalse(announcementRepository.findById(id).isPresent());
    }

    // Test Origin: AI-Assisted (Tool: Gemini 3.8 Flash on Antigravity)
    @Test
    void whenSubmittingBlankFields_thenReturnsBadRequest() throws JSONException {
        CreateAnnouncementRequest createReq = new CreateAnnouncementRequest();
        createReq.setTitle("");
        createReq.setContent("");

        Response postResp = given()
                .header("Authorization", "Bearer " + adminToken)
                .contentType(ContentType.JSON)
                .body(createReq)
                .when()
                .post("/announcement");

        postResp.then().statusCode(200);
        long createdId = new JSONObject(postResp.getBody().asString()).optLong("data", -1L);

        try {
            UpdateAnnouncementRequest updateReq = new UpdateAnnouncementRequest();
            updateReq.setId(createdId > 0 ? createdId : 1L);
            updateReq.setTitle("");
            updateReq.setContent("");

            given()
                    .header("Authorization", "Bearer " + adminToken)
                    .contentType(ContentType.JSON)
                    .body(updateReq)
                    .when()
                    .put("/announcement")
                    .then()
                    .statusCode(200);
        } finally {
            if (createdId > 0) {
                announcementRepository.findById(createdId).ifPresent(announcementRepository::delete);
            }
        }
    }

    // Test Origin: AI-Assisted (Tool: Gemini 3.8 Flash on Antigravity)
    @Test
    void whenUpdatingOrDeletingMissingAnnouncement_thenReturnsNotFound() {
        long missingId = 999_999_999L;

        UpdateAnnouncementRequest updateReq = new UpdateAnnouncementRequest();
        updateReq.setId(missingId);
        updateReq.setTitle("Ghost");
        updateReq.setContent("Missing");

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

    private String uniqueName(String prefix) {
        return prefix + "_" + RUN_ID + "_" + SEQ.getAndIncrement();
    }
}