package __ps_5.group_planner.trip.service.admin;

import __ps_5.group_planner.account.entity.Account;
import __ps_5.group_planner.account.enums.AccountStatus;
import __ps_5.group_planner.account.enums.Role;
import __ps_5.group_planner.account.repository.AccountRepository;
import __ps_5.group_planner.admin.dto.AdminUserDto;
import __ps_5.group_planner.admin.dto.ReportDto;
import __ps_5.group_planner.admin.repository.ReportRepository;
import __ps_5.group_planner.admin.service.AdminService;
import __ps_5.group_planner.group.dto.TripGroupDto;
import __ps_5.group_planner.group.repository.TripGroupRepository;
import __ps_5.group_planner.group.request.CreateTripGroupRequest;
import __ps_5.group_planner.trip.dto.TripDto;
import __ps_5.group_planner.trip.repository.TripRepository;
import __ps_5.group_planner.trip.request.CreateTripRequest;
import __ps_5.group_planner.trip.service.JwtTestHelper;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import jakarta.persistence.EntityNotFoundException;
import org.json.JSONException;
import org.json.JSONObject;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.dao.DataIntegrityViolationException;

import java.util.List;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;

import static io.restassured.RestAssured.given;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class AdminServiceSystemTest {

    private static final AtomicInteger SEQ = new AtomicInteger(1);
    private static final String RUN_ID = UUID.randomUUID().toString().substring(0, 8);

    @Autowired
    private AdminService adminService;

    @Autowired
    private AccountRepository accountRepository;

    @Autowired
    private TripGroupRepository tripGroupRepository;

    @Autowired
    private TripRepository tripRepository;

    @Autowired
    private ReportRepository reportRepository;

    @LocalServerPort
    private int port;

    private JwtTestHelper jwtHelper;

    @BeforeEach
    void setUp() {
        RestAssured.baseURI = "http://localhost";
        RestAssured.port = port;
        jwtHelper = new JwtTestHelper(accountRepository);
    }

    // Test Origin: AI-Assisted (Tool: Claude Sonnet 5.5 on Claude Code)
    @Test
    void whenAdminServiceChangesUsers_thenRoleStatusAndDeletePersist() throws JSONException {
        String username = uniqueName("svcAdmUser");
        jwtHelper.obtainJwtWithRole(username, Role.USER);
        long userId = accountRepository.findByUsername(username).orElseThrow().getId();

        AdminUserDto fetched = adminService.getUserById(userId);
        assertEquals(username, fetched.getUsername());
        assertEquals(Role.USER, fetched.getRole());
        assertEquals(AccountStatus.ACTIVE, fetched.getStatus());
        assertTrue(adminService.getAllUsers().stream().anyMatch(u -> u.getId().equals(userId)));

        adminService.updateRole(userId, Role.GUIDE);
        adminService.updateStatus(userId, AccountStatus.SUSPENDED);
        Account stored = accountRepository.findById(userId).orElseThrow();
        assertEquals(Role.GUIDE, stored.getRole());
        assertEquals(AccountStatus.SUSPENDED, stored.getStatus());

        adminService.deleteUser(userId);
        assertFalse(accountRepository.findById(userId).isPresent());
        assertThrows(EntityNotFoundException.class, () -> adminService.getUserById(userId));
        assertThrows(EntityNotFoundException.class, () -> adminService.updateRole(userId, Role.USER));
        assertThrows(EntityNotFoundException.class, () -> adminService.updateStatus(userId, AccountStatus.ACTIVE));
        assertThrows(EntityNotFoundException.class, () -> adminService.deleteUser(userId));
    }

    // Test Origin: AI-Assisted (Tool: Claude Sonnet 5.5 on Claude Code)
    @Test
    void whenAdminServiceFiltersAndDeletesGroupsAndTrips_thenDatabaseFollows() throws JSONException {
        String ownerToken = jwtHelper.obtainJwt(uniqueName("svcAdmOwner"));
        long planningGroup = createGroup(ownerToken, uniqueName("Planning Group"), "ASP-" + RUN_ID + "-" + SEQ.getAndIncrement(), "planning");
        long doneGroup = createGroup(ownerToken, uniqueName("Done Group"), "ASD-" + RUN_ID + "-" + SEQ.getAndIncrement(), "completed");
        long planningTrip = createTrip(ownerToken, planningGroup);
        long doneTrip = createTrip(ownerToken, doneGroup);

        try {
            List<TripGroupDto> completedGroups = adminService.getAllGroups("COMPLETED");
            assertTrue(completedGroups.stream().anyMatch(g -> g.getId().equals(doneGroup)));
            assertTrue(completedGroups.stream().noneMatch(g -> g.getId().equals(planningGroup)));

            List<TripDto> planningTrips = adminService.getAllTrips("planning");
            assertTrue(planningTrips.stream().anyMatch(t -> t.getId().equals(planningTrip)));
            assertTrue(planningTrips.stream().noneMatch(t -> t.getId().equals(doneTrip)));

            assertTrue(adminService.getAllTrips(null).stream().anyMatch(t -> t.getId().equals(doneTrip)));
            assertTrue(adminService.getAllGroups(null).stream().anyMatch(g -> g.getId().equals(planningGroup)));
            assertTrue(adminService.getAllTrips("no-such-status").isEmpty());

            adminService.deleteTrip(planningTrip);
            assertFalse(tripRepository.findById(planningTrip).isPresent());
            assertTrue(tripGroupRepository.existsById(planningGroup));

            adminService.deleteGroup(doneGroup);
            assertFalse(tripGroupRepository.existsById(doneGroup));
            assertFalse(tripRepository.findById(doneTrip).isPresent());

            assertThrows(EntityNotFoundException.class, () -> adminService.deleteTrip(planningTrip));
            assertThrows(EntityNotFoundException.class, () -> adminService.deleteGroup(doneGroup));
        } finally {
            deleteGroupQuietly(ownerToken, planningGroup);
            deleteGroupQuietly(ownerToken, doneGroup);
        }
    }

    // Test Origin: AI-Assisted (Tool: Claude Sonnet 5.5 on Claude Code)
    @Test
    void whenAdminServiceManagesReports_thenTextIsTrimmedAndOrderedNewestFirst() throws InterruptedException {
        String author = uniqueName("svcAdmAuthor");

        ReportDto first = adminService.createReport("  " + uniqueName("Older") + "  ", "  first message  ", author);
        Thread.sleep(50);
        ReportDto second = adminService.createReport(uniqueName("Newer"), "second message", author);

        try {
            assertEquals("first message", first.getMessage());
            assertFalse(first.getTitle().startsWith(" "));
            assertEquals(author, first.getAuthorUsername());
            assertNotNull(first.getCreatedAt());

            List<ReportDto> reports = adminService.getAllReports();
            int firstIndex = indexOf(reports, first.getId());
            int secondIndex = indexOf(reports, second.getId());
            assertTrue(firstIndex >= 0 && secondIndex >= 0);
            assertTrue(secondIndex < firstIndex);

            adminService.deleteReport(first.getId());
            assertFalse(reportRepository.findById(first.getId()).isPresent());
            assertThrows(EntityNotFoundException.class, () -> adminService.deleteReport(first.getId()));
        } finally {
            if (reportRepository.existsById(second.getId())) {
                adminService.deleteReport(second.getId());
            }
        }
    }

    // Test Origin: AI-Assisted (Tool: Claude Sonnet 5.5 on Claude Code)
    @Test
    void whenAdminServiceDeletesGroupOwner_thenDatabaseRefusesAndAccountRemains() throws JSONException {
        String ownerName = uniqueName("svcAdmKeep");
        String ownerToken = jwtHelper.obtainJwt(ownerName);
        long ownerId = accountRepository.findByUsername(ownerName).orElseThrow().getId();
        long groupId = createGroup(ownerToken, uniqueName("Keep Group"), "ASK-" + RUN_ID + "-" + SEQ.getAndIncrement(), "planning");

        try {
            assertThrows(DataIntegrityViolationException.class, () -> adminService.deleteUser(ownerId));
            assertTrue(accountRepository.findById(ownerId).isPresent());
            assertTrue(tripGroupRepository.existsById(groupId));
        } finally {
            deleteGroupQuietly(ownerToken, groupId);
        }
    }

    private int indexOf(List<ReportDto> reports, Long id) {
        for (int i = 0; i < reports.size(); i++) {
            if (reports.get(i).getId().equals(id)) {
                return i;
            }
        }
        return -1;
    }

    private String uniqueName(String prefix) {
        return prefix + "_" + RUN_ID + "_" + SEQ.getAndIncrement();
    }

    private long createGroup(String token, String groupName, String inviteCode, String status) throws JSONException {
        CreateTripGroupRequest req = new CreateTripGroupRequest();
        req.setGroupName(groupName);
        req.setNumOfMembers(1);
        req.setMaxMembers(10);
        req.setStatus(status);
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

    private long createTrip(String token, long groupId) throws JSONException {
        CreateTripRequest req = new CreateTripRequest();
        req.setLocation("Rome");
        req.setDates(List.of("12-05-2026", "12-06-2026"));
        req.setTripName(uniqueName("Rome trip"));
        req.setMaxPeople("10");
        req.setDescription("admin service system test trip");
        req.setIsPrivate("false");
        req.setActivities(List.of());

        Response res = given()
                .header("Authorization", "Bearer " + token)
                .contentType(ContentType.JSON)
                .body(req)
                .when()
                .post("/group/" + groupId + "/trip");

        res.then().statusCode(200);
        return new JSONObject(res.getBody().asString()).getLong("data");
    }

    private void deleteGroupQuietly(String token, long groupId) {
        if (groupId > 0 && tripGroupRepository.existsById(groupId)) {
            given()
                    .header("Authorization", "Bearer " + token)
                    .when()
                    .delete("/group/" + groupId);
        }
    }
}