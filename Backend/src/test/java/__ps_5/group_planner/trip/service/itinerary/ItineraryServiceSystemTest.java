package __ps_5.group_planner.trip.service.itinerary;

import __ps_5.group_planner.account.entity.Account;
import __ps_5.group_planner.account.repository.AccountRepository;
import __ps_5.group_planner.group.repository.TripGroupRepository;
import __ps_5.group_planner.group.request.CreateTripGroupRequest;
import __ps_5.group_planner.itinerary.dto.ItineraryItemDto;
import __ps_5.group_planner.itinerary.repository.ItineraryItemRepository;
import __ps_5.group_planner.itinerary.request.CreateItineraryItemRequest;
import __ps_5.group_planner.itinerary.request.UpdateItineraryItemRequest;
import __ps_5.group_planner.itinerary.service.ItineraryService;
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
import org.springframework.security.access.AccessDeniedException;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;

import static io.restassured.RestAssured.given;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class ItineraryServiceSystemTest {

    private static final AtomicInteger SEQ = new AtomicInteger(1);
    private static final String RUN_ID = UUID.randomUUID().toString().substring(0, 8);

    @Autowired
    private ItineraryService itineraryService;

    @Autowired
    private ItineraryItemRepository itineraryItemRepository;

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

    // Test Origin: AI-Assisted (Tool: Claude Sonnet 5.5 on Claude Code)
    @Test
    void whenCreatingUpdatingAndDeletingItems_thenServicePersistsEachStep() throws JSONException {
        String ownerName = uniqueName("svcItinOwner");
        String ownerToken = jwtHelper.obtainJwt(ownerName);
        Account owner = accountRepository.findByUsername(ownerName).orElseThrow();
        long groupId = createGroup(ownerToken, uniqueName("Svc Itin Group"), "SIT-" + RUN_ID + "-" + SEQ.getAndIncrement());

        try {
            long tripId = createTrip(ownerToken, groupId);

            ItineraryItemDto created = itineraryService.createItineraryItem(
                    tripId, owner.getId(), ownerName, createRequest("Walking tour", LocalDate.of(2026, 12, 5), LocalTime.of(9, 0), "Old town"));
            assertNotNull(created.getId());
            assertEquals(tripId, created.getTripId());
            assertEquals(ownerName, created.getCreatedBy());
            assertTrue(itineraryItemRepository.findById(created.getId()).isPresent());

            UpdateItineraryItemRequest update = new UpdateItineraryItemRequest();
            update.setTitle("Private walking tour");
            ItineraryItemDto updated = itineraryService.updateItineraryItem(tripId, created.getId(), owner.getId(), update);
            assertEquals("Private walking tour", updated.getTitle());
            // fields left out of the update keep their old values
            assertEquals("Old town", updated.getLocation());
            assertEquals(LocalTime.of(9, 0), updated.getTime());

            ItineraryItemDto fetched = itineraryService.getItineraryItem(tripId, created.getId(), owner.getId());
            assertEquals("Private walking tour", fetched.getTitle());

            itineraryService.deleteItineraryItem(tripId, created.getId(), owner.getId());
            assertFalse(itineraryItemRepository.findById(created.getId()).isPresent());
            assertThrows(EntityNotFoundException.class,
                    () -> itineraryService.getItineraryItem(tripId, created.getId(), owner.getId()));
        } finally {
            deleteGroupQuietly(ownerToken, groupId);
        }
    }

    // Test Origin: AI-Assisted (Tool: Claude Sonnet 5.5 on Claude Code)
    @Test
    void whenListingItinerary_thenItemsAreSortedByDateThenTimeAndFilteredByDay() throws JSONException {
        String ownerName = uniqueName("svcItinSort");
        String ownerToken = jwtHelper.obtainJwt(ownerName);
        Account owner = accountRepository.findByUsername(ownerName).orElseThrow();
        long groupId = createGroup(ownerToken, uniqueName("Svc Sort Group"), "SIS-" + RUN_ID + "-" + SEQ.getAndIncrement());

        try {
            long tripId = createTrip(ownerToken, groupId);
            LocalDate dayOne = LocalDate.of(2026, 12, 5);
            LocalDate dayTwo = LocalDate.of(2026, 12, 6);
            ItineraryItemDto late = itineraryService.createItineraryItem(tripId, owner.getId(), ownerName,
                    createRequest("Late", dayOne, LocalTime.of(21, 0), "Bar"));
            ItineraryItemDto early = itineraryService.createItineraryItem(tripId, owner.getId(), ownerName,
                    createRequest("Early", dayOne, LocalTime.of(7, 30), "Cafe"));
            ItineraryItemDto next = itineraryService.createItineraryItem(tripId, owner.getId(), ownerName,
                    createRequest("Next day", dayTwo, LocalTime.of(6, 0), "Station"));

            List<ItineraryItemDto> all = itineraryService.getItinerary(tripId, owner.getId(), null);
            assertEquals(List.of(early.getId(), late.getId(), next.getId()),
                    all.stream().map(ItineraryItemDto::getId).toList());

            List<ItineraryItemDto> dayTwoItems = itineraryService.getItinerary(tripId, owner.getId(), dayTwo);
            assertEquals(1, dayTwoItems.size());
            assertEquals(next.getId(), dayTwoItems.get(0).getId());

            assertTrue(itineraryService.getItinerary(tripId, owner.getId(), LocalDate.of(2031, 1, 1)).isEmpty());
        } finally {
            deleteGroupQuietly(ownerToken, groupId);
        }
    }

    // Test Origin: AI-Assisted (Tool: Claude Sonnet 5.5 on Claude Code)
    @Test
    void whenOutsiderOrBlankValuesOrUnknownIdsAreUsed_thenServiceRejectsThem() throws JSONException {
        String ownerName = uniqueName("svcItinSec");
        String ownerToken = jwtHelper.obtainJwt(ownerName);
        String outsiderName = uniqueName("svcItinOut");
        jwtHelper.obtainJwt(outsiderName);
        Account owner = accountRepository.findByUsername(ownerName).orElseThrow();
        Account outsider = accountRepository.findByUsername(outsiderName).orElseThrow();
        long groupId = createGroup(ownerToken, uniqueName("Svc Sec Group"), "SIX-" + RUN_ID + "-" + SEQ.getAndIncrement());

        try {
            long tripId = createTrip(ownerToken, groupId);
            ItineraryItemDto item = itineraryService.createItineraryItem(tripId, owner.getId(), ownerName,
                    createRequest("Secret", LocalDate.of(2026, 12, 5), LocalTime.of(10, 0), "Hidden spot"));

            assertThrows(AccessDeniedException.class, () -> itineraryService.getItinerary(tripId, outsider.getId(), null));
            assertThrows(AccessDeniedException.class,
                    () -> itineraryService.getItineraryItem(tripId, item.getId(), outsider.getId()));
            assertThrows(AccessDeniedException.class,
                    () -> itineraryService.deleteItineraryItem(tripId, item.getId(), outsider.getId()));
            assertTrue(itineraryItemRepository.findById(item.getId()).isPresent());

            UpdateItineraryItemRequest blankTitle = new UpdateItineraryItemRequest();
            blankTitle.setTitle("  ");
            assertThrows(IllegalArgumentException.class,
                    () -> itineraryService.updateItineraryItem(tripId, item.getId(), owner.getId(), blankTitle));
            UpdateItineraryItemRequest blankLocation = new UpdateItineraryItemRequest();
            blankLocation.setLocation("");
            assertThrows(IllegalArgumentException.class,
                    () -> itineraryService.updateItineraryItem(tripId, item.getId(), owner.getId(), blankLocation));
            assertEquals("Secret", itineraryService.getItineraryItem(tripId, item.getId(), owner.getId()).getTitle());

            assertThrows(EntityNotFoundException.class, () -> itineraryService.getItinerary(999999999L, owner.getId(), null));
            assertThrows(EntityNotFoundException.class,
                    () -> itineraryService.getItineraryItem(tripId, 999999999L, owner.getId()));
        } finally {
            deleteGroupQuietly(ownerToken, groupId);
        }
    }

    private String uniqueName(String prefix) {
        return prefix + "_" + RUN_ID + "_" + SEQ.getAndIncrement();
    }

    private CreateItineraryItemRequest createRequest(String title, LocalDate date, LocalTime time, String location) {
        CreateItineraryItemRequest request = new CreateItineraryItemRequest();
        request.setTitle(title);
        request.setDate(date);
        request.setTime(time);
        request.setLocation(location);
        return request;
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

    private long createTrip(String token, long groupId) throws JSONException {
        CreateTripRequest req = new CreateTripRequest();
        req.setLocation("Rome");
        req.setDates(List.of("12-05-2026", "12-06-2026"));
        req.setTripName(uniqueName("Rome trip"));
        req.setMaxPeople("10");
        req.setDescription("itinerary service system test trip");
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
