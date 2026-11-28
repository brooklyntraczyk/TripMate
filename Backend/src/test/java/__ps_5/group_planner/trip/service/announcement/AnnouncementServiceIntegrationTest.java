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

import java.util.concurrent.atomic.AtomicInteger;

import static io.restassured.RestAssured.given;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class AnnouncementServiceIntegrationTest {

    private static final AtomicInteger SEQ = new AtomicInteger(1);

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

        CreateAnnouncementRequest req = new CreateAnnouncementRequest();
        req.setTitle(title);
        req.setContent("System maintenance tonight");

        Response createResp = given()
                .header("Authorization", "Bearer " + adminToken)
                .contentType(ContentType.JSON)
                .body(req)
                .when()
                .post("/announcement");

        assertEquals(200, createResp.getStatusCode(), createResp.getBody().asString());
        long createdId = new JSONObject(createResp.getBody().asString()).getLong("data");
        assertTrue(createdId > 0);

        try {
            var savedOpt = announcementRepository.findById(createdId);
            assertTrue(savedOpt.isPresent());
            assertEquals(expectedCreator.getId(), savedOpt.get().getCreator().getId());

            Response allResp = given()
                    .header("Authorization", "Bearer " + adminToken)
                    .when()
                    .get("/announcement/all");

            assertEquals(200, allResp.getStatusCode());
            JSONArray list = new JSONObject(allResp.getBody().asString()).getJSONArray("data");
            boolean found = false;
            for (int i = 0; i < list.length(); i++) {
                if (list.getJSONObject(i).optLong("id", -1L) == createdId) {
                    found = true;
                    break;
                }
            }
            assertTrue(found);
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

        assertEquals(200, createResp.getStatusCode(), createResp.getBody().asString());
        long id = new JSONObject(createResp.getBody().asString()).getLong("data");

        try {
            String updatedTitle = uniqueName("Updated");
            UpdateAnnouncementRequest updateReq = new UpdateAnnouncementRequest();
            updateReq.setId(id);
            updateReq.setTitle(updatedTitle);
            updateReq.setContent("Revised body");

            Response updateResp = given()
                    .header("Authorization", "Bearer " + adminToken)
                    .contentType(ContentType.JSON)
                    .body(updateReq)
                    .when()
                    .put("/announcement");

            assertEquals(200, updateResp.getStatusCode(), updateResp.getBody().asString());
            assertEquals(updatedTitle, announcementRepository.findById(id).orElseThrow().getTitle());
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

        assertEquals(200, createResp.getStatusCode(), createResp.getBody().asString());
        long id = new JSONObject(createResp.getBody().asString()).getLong("data");

        Response deleteResp = given()
                .header("Authorization", "Bearer " + adminToken)
                .when()
                .delete("/announcement/" + id);

        assertEquals(200, deleteResp.getStatusCode(), deleteResp.getBody().asString());
        assertFalse(announcementRepository.findById(id).isPresent());
    }

    // Test Origin: AI-Assisted (Tool: Gemini 3.8 Flash on Antigravity)
    @Test
    void whenUpdatingOrDeletingMissingAnnouncement_thenThrowsNotFoundResponse() {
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
        return prefix + "_" + SEQ.getAndIncrement();
    }
}