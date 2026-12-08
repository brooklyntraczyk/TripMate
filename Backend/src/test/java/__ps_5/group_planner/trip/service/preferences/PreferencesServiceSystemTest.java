package __ps_5.group_planner.trip.service.preferences;

import __ps_5.group_planner.account.dto.PreferencesDto;
import __ps_5.group_planner.account.repository.AccountRepository;
import __ps_5.group_planner.account.repository.PreferencesRepository;
import __ps_5.group_planner.account.request.PreferencesRequest;
import __ps_5.group_planner.account.service.PreferencesService;
import __ps_5.group_planner.trip.service.JwtTestHelper;
import io.restassured.RestAssured;
import org.json.JSONException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class PreferencesServiceSystemTest {

    private static final AtomicInteger SEQ = new AtomicInteger(1);
    private static final String RUN_ID = UUID.randomUUID().toString().substring(0, 8);

    @Autowired
    private PreferencesService preferencesService;

    @Autowired
    private PreferencesRepository preferencesRepository;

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
    void whenSavingReadingAndDeletingPreferences_thenServicePersistsEachStep() throws JSONException {
        String username = uniqueName("svcPref");
        jwtHelper.obtainJwt(username);
        long accountId = accountRepository.findByUsername(username).orElseThrow().getId();

        try {
            assertFalse(preferencesRepository.findByAccountUsername(username).isPresent());

            PreferencesDto saved = preferencesService.savePreferences(username, request("Spain", "1500"));
            assertNotNull(saved.getId());
            assertEquals(accountId, saved.getAccountId());
            assertEquals("Spain", saved.getCountries());
            assertTrue(preferencesRepository.findByAccountUsername(username).isPresent());

            PreferencesDto fetched = preferencesService.getPreferences(username);
            assertEquals(saved.getId(), fetched.getId());
            assertEquals("1500", fetched.getBudget());

            preferencesService.deletePreferences(username);
            assertFalse(preferencesRepository.findByAccountUsername(username).isPresent());
            assertTrue(accountRepository.findById(accountId).isPresent());
        } finally {
            deleteQuietly(username);
        }
    }

    // Test Origin: AI-Assisted (Tool: Claude Sonnet 5.5 on Claude Code)
    @Test
    void whenSavingTwice_thenSameRecordIsUpdatedAndUnsetFieldsAreCleared() throws JSONException {
        String username = uniqueName("svcPrefTwice");
        jwtHelper.obtainJwt(username);

        try {
            PreferencesRequest first = request("Spain", "1500");
            first.setSeason("Winter");
            PreferencesDto firstSave = preferencesService.savePreferences(username, first);
            assertEquals("Winter", firstSave.getSeason());

            PreferencesDto secondSave = preferencesService.savePreferences(username, request("Portugal", "900"));
            assertEquals(firstSave.getId(), secondSave.getId());
            assertEquals("Portugal", secondSave.getCountries());
            assertNull(secondSave.getSeason());

            assertEquals(1, preferencesRepository.findAll().stream()
                    .filter(p -> p.getAccount().getUsername().equals(username)).count());
        } finally {
            deleteQuietly(username);
        }
    }

    // Test Origin: AI-Assisted (Tool: Claude Sonnet 5.5 on Claude Code)
    @Test
    void whenListingAndUsingMissingData_thenListContainsSavedAndMissingThrowsNotFound() throws JSONException {
        String username = uniqueName("svcPrefList");
        jwtHelper.obtainJwt(username);
        String noPrefsName = uniqueName("svcPrefNone");
        jwtHelper.obtainJwt(noPrefsName);

        try {
            PreferencesDto saved = preferencesService.savePreferences(username, request("Greece", "2500"));

            assertTrue(preferencesService.listAllPreferences().stream()
                    .anyMatch(p -> p.getId().equals(saved.getId())));

            ResponseStatusException missingPrefs = assertThrows(ResponseStatusException.class,
                    () -> preferencesService.getPreferences(noPrefsName));
            assertEquals(HttpStatus.NOT_FOUND, missingPrefs.getStatusCode());

            assertThrows(ResponseStatusException.class,
                    () -> preferencesService.deletePreferences(noPrefsName));

            ResponseStatusException missingAccount = assertThrows(ResponseStatusException.class,
                    () -> preferencesService.savePreferences(uniqueName("ghost"), request("X", "1")));
            assertEquals(HttpStatus.NOT_FOUND, missingAccount.getStatusCode());
        } finally {
            deleteQuietly(username);
        }
    }

    private String uniqueName(String prefix) {
        return prefix + "_" + RUN_ID + "_" + SEQ.getAndIncrement();
    }

    private PreferencesRequest request(String countries, String budget) {
        PreferencesRequest request = new PreferencesRequest();
        request.setCountries(countries);
        request.setBudget(budget);
        return request;
    }

    private void deleteQuietly(String username) {
        try {
            preferencesService.deletePreferences(username);
        } catch (ResponseStatusException ignored) {
            // nothing to clean up
        }
    }
}