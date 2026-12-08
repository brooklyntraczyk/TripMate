package __ps_5.group_planner.trip.service.guide;

import __ps_5.group_planner.account.enums.Role;
import __ps_5.group_planner.account.repository.AccountRepository;
import __ps_5.group_planner.guide.dto.GuideDto;
import __ps_5.group_planner.guide.repository.GuideRepository;
import __ps_5.group_planner.guide.request.GuideRequest;
import __ps_5.group_planner.guide.service.GuideService;
import __ps_5.group_planner.trip.service.JwtTestHelper;
import jakarta.persistence.EntityNotFoundException;
import io.restassured.RestAssured;
import org.json.JSONException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;

import java.util.List;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class GuideServiceSystemTest {

    private static final AtomicInteger SEQ = new AtomicInteger(1);
    private static final String RUN_ID = UUID.randomUUID().toString().substring(0, 8);

    @Autowired
    private GuideService guideService;

    @Autowired
    private GuideRepository guideRepository;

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

    // Test Origin: AI-Assisted (Tool: Claude Sonnet 5.5 on Claude Code)
    @Test
    void whenCreatingUpdatingAndDeletingGuide_thenServicePersistsEachStep() throws JSONException {
        String guideName = uniqueName("svcGuide");
        jwtHelper.obtainJwtWithRole(guideName, Role.GUIDE);

        try {
            GuideRequest create = request("  " + uniqueName("Svc Guide") + "  ");
            create.setPictures(List.of("pic-a", "pic-b"));
            create.setDescription("original");
            Long id = guideService.createGuide(create, guideName);

            assertNotNull(id);
            assertTrue(guideRepository.existsByGuideUsers_Username(guideName));
            GuideDto fetched = guideService.getGuideById(id);
            assertEquals(create.getTitle().trim(), fetched.getTitle());
            assertEquals(2, fetched.getPictures().size());
            assertEquals(List.of(guideName), fetched.getGuideUsers());

            GuideRequest update = request(uniqueName("Svc Guide Updated"));
            update.setLocation("Venice");
            guideService.updateMyGuide(update, guideName);
            GuideDto mine = guideService.getMyGuide(guideName);
            assertEquals(id, mine.getId());
            assertEquals("Venice", mine.getLocation());
            assertTrue(mine.getPictures().isEmpty(), "pictures not in the update request are cleared");

            guideService.deleteMyGuide(guideName);
            assertFalse(guideRepository.existsById(id));
            assertThrows(EntityNotFoundException.class, () -> guideService.getGuideById(id));
            assertThrows(EntityNotFoundException.class, () -> guideService.getMyGuide(guideName));
        } finally {
            deleteQuietly(guideName);
        }
    }

    // Test Origin: AI-Assisted (Tool: Claude Sonnet 5.5 on Claude Code)
    @Test
    void whenSearchingByTitle_thenOnlyMatchingGuidesAreReturned() throws JSONException {
        String firstName = uniqueName("svcSearchA");
        String secondName = uniqueName("svcSearchB");
        jwtHelper.obtainJwtWithRole(firstName, Role.GUIDE);
        jwtHelper.obtainJwtWithRole(secondName, Role.GUIDE);
        String needle = "Kyoto" + RUN_ID;

        try {
            Long wanted = guideService.createGuide(request("Hidden " + needle + " Gardens"), firstName);
            Long other = guideService.createGuide(request(uniqueName("Unrelated")), secondName);

            List<GuideDto> found = guideService.getAllGuides(needle.toLowerCase());
            assertTrue(found.stream().anyMatch(g -> g.getId().equals(wanted)));
            assertTrue(found.stream().noneMatch(g -> g.getId().equals(other)));

            List<GuideDto> all = guideService.getAllGuides(null);
            assertTrue(all.stream().anyMatch(g -> g.getId().equals(wanted)));
            assertTrue(all.stream().anyMatch(g -> g.getId().equals(other)));
        } finally {
            deleteQuietly(firstName);
            deleteQuietly(secondName);
        }
    }

    // Test Origin: AI-Assisted (Tool: Claude Sonnet 5.5 on Claude Code)
    @Test
    void whenGuideHasCoGuideAndRulesAreBroken_thenServiceRejectsAndKeepsData() throws JSONException {
        String ownerName = uniqueName("svcOwner");
        String coName = uniqueName("svcCo");
        String otherName = uniqueName("svcOther");
        String travelerName = uniqueName("svcTraveler");
        jwtHelper.obtainJwtWithRole(ownerName, Role.GUIDE);
        jwtHelper.obtainJwtWithRole(coName, Role.GUIDE);
        jwtHelper.obtainJwtWithRole(otherName, Role.GUIDE);
        jwtHelper.obtainJwt(travelerName);

        try {
            GuideRequest shared = request(uniqueName("Shared Guide"));
            shared.setGuideUsers(List.of(coName));
            Long id = guideService.createGuide(shared, ownerName);

            GuideDto viaCo = guideService.getMyGuide(coName);
            assertEquals(id, viaCo.getId());
            assertTrue(viaCo.getGuideUsers().containsAll(List.of(ownerName, coName)));

            assertThrows(IllegalStateException.class,
                    () -> guideService.createGuide(request(uniqueName("Second")), ownerName));
            assertThrows(IllegalStateException.class,
                    () -> guideService.createGuide(request(uniqueName("Co again")), coName));

            GuideRequest withTraveler = request(uniqueName("Bad"));
            withTraveler.setGuideUsers(List.of(travelerName));
            assertThrows(IllegalArgumentException.class, () -> guideService.createGuide(withTraveler, otherName));

            GuideRequest withGhost = request(uniqueName("Ghost"));
            withGhost.setGuideUsers(List.of(uniqueName("nobody")));
            assertThrows(EntityNotFoundException.class, () -> guideService.createGuide(withGhost, otherName));

            // failed creates left no guide behind for the other user
            assertFalse(guideRepository.existsByGuideUsers_Username(otherName));
            assertEquals(2, guideService.getGuideById(id).getGuideUsers().size());
        } finally {
            deleteQuietly(ownerName);
            deleteQuietly(otherName);
        }
    }

    private String uniqueName(String prefix) {
        return prefix + "_" + RUN_ID + "_" + SEQ.getAndIncrement();
    }

    private GuideRequest request(String title) {
        GuideRequest request = new GuideRequest();
        request.setTitle(title);
        return request;
    }

    private void deleteQuietly(String username) {
        try {
            guideService.deleteMyGuide(username);
        } catch (EntityNotFoundException ignored) {
            // nothing to clean up
        }
    }
}