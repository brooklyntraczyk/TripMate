package __ps_5.group_planner.trip.service.poll;

import __ps_5.group_planner.account.entity.Account;
import __ps_5.group_planner.account.repository.AccountRepository;
import __ps_5.group_planner.group.entity.TripGroup;
import __ps_5.group_planner.group.repository.TripGroupRepository;
import __ps_5.group_planner.group.request.CreateTripGroupRequest;
import __ps_5.group_planner.polls.dto.PollDto;
import __ps_5.group_planner.polls.dto.PollVoteDto;
import __ps_5.group_planner.polls.entity.PollOption;
import __ps_5.group_planner.polls.repository.PollOptionRepository;
import __ps_5.group_planner.polls.repository.PollRepository;
import __ps_5.group_planner.polls.request.CreatePollRequest;
import __ps_5.group_planner.polls.request.UpdatePollRequest;
import __ps_5.group_planner.polls.service.PollService;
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

import java.util.List;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;

import static io.restassured.RestAssured.given;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class PollServiceSystemTest {

    private static final AtomicInteger SEQ = new AtomicInteger(1);
    private static final String RUN_ID = UUID.randomUUID().toString().substring(0, 8);

    @Autowired
    private PollService pollService;

    @Autowired
    private PollRepository pollRepository;

    @Autowired
    private PollOptionRepository pollOptionRepository;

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
    void whenCreatingUpdatingAndDeletingPoll_thenServicePersistsAndCleansUp() throws JSONException {
        String username = uniqueName("svcPollOwner");
        String token = jwtHelper.obtainJwt(username);
        Account owner = accountRepository.findByUsername(username).orElseThrow();
        long groupId = createGroup(token, uniqueName("Svc Poll Group"), "PLLS-LC-" + RUN_ID + "-" + SEQ.getAndIncrement());
        TripGroup group = tripGroupRepository.findById(groupId).orElseThrow();

        Long pollId = null;
        try {
            String initialQuestion = uniqueName("Which cabin should we book?");
            String initialDescription = "Looking for 3 bedrooms near the lake";
            CreatePollRequest createReq = new CreatePollRequest();
            createReq.setQuestion(initialQuestion);
            createReq.setDescription(initialDescription);

            pollId = pollService.createPoll(owner.getId(), group.getId(), createReq);
            assertNotNull(pollId);
            assertTrue(pollRepository.findById(pollId).isPresent());

            PollDto fetched = pollService.getPollById(pollId);
            assertEquals(pollId, fetched.getId());
            assertEquals(initialQuestion, fetched.getQuestion());
            assertEquals(initialDescription, fetched.getDescription());
            assertEquals(groupId, fetched.getTripGroupId());

            List<PollDto> groupPolls = pollService.getPollsByGroupId(groupId);
            Long finalPollId1 = pollId;
            assertTrue(groupPolls.stream().anyMatch(p -> p.getId().equals(finalPollId1)));

            List<PollDto> allPolls = pollService.getAllPolls();
            Long finalPollId = pollId;
            assertTrue(allPolls.stream().anyMatch(p -> p.getId().equals(finalPollId)));

            String updatedQuestion = uniqueName("Which lake cabin should we book?");
            String updatedDescription = "Updated with dock access requirement";
            UpdatePollRequest updateReq = new UpdatePollRequest();
            updateReq.setQuestion(updatedQuestion);
            updateReq.setDescription(updatedDescription);

            pollService.updatePoll(pollId, updateReq);

            PollDto afterUpdate = pollService.getPollById(pollId);
            assertEquals(updatedQuestion, afterUpdate.getQuestion());
            assertEquals(updatedDescription, afterUpdate.getDescription());

            pollService.deletePoll(pollId);
            assertFalse(pollRepository.findById(pollId).isPresent());
            pollId = null;
        } finally {
            deletePollQuietly(pollId);
            deleteGroupQuietly(token, groupId);
        }
    }

    // Test Origin: AI-Assisted (Tool: Gemini 3.8 Flash on Antigravity)
    @Test
    void whenCreatingUpdatingAndDeletingOptions_thenOptionsReflectChangesAndCascadeOnPollDelete() throws JSONException {
        String username = uniqueName("svcOptOwner");
        String token = jwtHelper.obtainJwt(username);
        Account owner = accountRepository.findByUsername(username).orElseThrow();
        long groupId = createGroup(token, uniqueName("Svc Option Group"), "PLLS-OP-" + RUN_ID + "-" + SEQ.getAndIncrement());

        CreatePollRequest createReq = new CreatePollRequest();
        createReq.setQuestion(uniqueName("Choose rental car size"));
        createReq.setDescription("Luggage and gear capacity");
        Long pollId = pollService.createPoll(owner.getId(), groupId, createReq);

        Long opt1 = null;
        Long opt2 = null;
        try {
            opt1 = pollService.createPollOption(pollId, "Compact SUV");
            opt2 = pollService.createPollOption(pollId, "Full-Size Van");
            assertNotNull(opt1);
            assertNotNull(opt2);

            List<PollOption> options = pollService.getPollOptions(pollId);
            assertEquals(2, options.size());
            Long finalOpt = opt1;
            assertTrue(options.stream().anyMatch(o -> o.getId().equals(finalOpt) && "Compact SUV".equals(o.getOptionText())));
            Long finalOpt1 = opt2;
            assertTrue(options.stream().anyMatch(o -> o.getId().equals(finalOpt1) && "Full-Size Van".equals(o.getOptionText())));

            pollService.updatePollOption(opt1, "AWD Crossover");
            PollOption updatedOpt1 = pollOptionRepository.findById(opt1).orElseThrow();
            assertEquals("AWD Crossover", updatedOpt1.getOptionText());

            pollService.deletePollOption(opt2);
            assertFalse(pollOptionRepository.findById(opt2).isPresent());
            opt2 = null;

            // Deleting the poll should cascade and remove remaining options
            pollService.deletePoll(pollId);
            assertFalse(pollRepository.findById(pollId).isPresent());
            assertFalse(pollOptionRepository.findById(opt1).isPresent());
            pollId = null;
            opt1 = null;
        } finally {
            deleteOptionQuietly(opt2);
            deleteOptionQuietly(opt1);
            deletePollQuietly(pollId);
            deleteGroupQuietly(token, groupId);
        }
    }

    // Test Origin: AI-Assisted (Tool: Gemini 3.8 Flash on Antigravity)
    @Test
    void whenCastingSwitchingAndRemovingVotes_thenVoteCountsAndVoterInfoStayAccurate() throws JSONException {
        String userA = uniqueName("svcVoterA");
        String userB = uniqueName("svcVoterB");
        String tokenA = jwtHelper.obtainJwt(userA);
        jwtHelper.obtainJwt(userB);

        Account voterA = accountRepository.findByUsername(userA).orElseThrow();
        Account voterB = accountRepository.findByUsername(userB).orElseThrow();

        long groupId = createGroup(tokenA, uniqueName("Svc Vote Group"), "PLLS-VT-" + RUN_ID + "-" + SEQ.getAndIncrement());

        CreatePollRequest createReq = new CreatePollRequest();
        createReq.setQuestion(uniqueName("Day 2 activity"));
        createReq.setDescription("Cast one vote per poll");
        Long pollId = pollService.createPoll(voterA.getId(), groupId, createReq);

        Long optionA = pollService.createPollOption(pollId, "Kayak Tour");
        Long optionB = pollService.createPollOption(pollId, "Mountain Bike Rental");

        try {
            pollService.castVote(voterA.getId(), optionA);
            pollService.castVote(voterB.getId(), optionA);

            List<PollVoteDto> votesForA = pollService.getVotesForOption(optionA);
            assertEquals(2, votesForA.size());

            // Switch voterB's vote from optionA to optionB within the same poll
            pollService.castVote(voterB.getId(), optionB);

            votesForA = pollService.getVotesForOption(optionA);
            assertEquals(1, votesForA.size());
            assertEquals(voterA.getId(), votesForA.get(0).getVoterId());
            assertEquals(userA, votesForA.get(0).getVoterUsername());

            List<PollVoteDto> votesForB = pollService.getVotesForOption(optionB);
            assertEquals(1, votesForB.size());
            assertEquals(voterB.getId(), votesForB.get(0).getVoterId());
            assertEquals(userB, votesForB.get(0).getVoterUsername());

            // Remove voterB's vote on this poll
            pollService.removeVote(voterB.getId(), pollId);
            assertTrue(pollService.getVotesForOption(optionB).isEmpty());
        } finally {
            deletePollQuietly(pollId);
            deleteGroupQuietly(tokenA, groupId);
        }
    }

    // Test Origin: AI-Assisted (Tool: Gemini 3.8 Flash on Antigravity)
    @Test
    void whenOperatingOnMissingEntities_thenThrowsEntityNotFoundException() {
        long missingId = 999_999_999L;

        assertThrows(EntityNotFoundException.class, () -> pollService.getPollById(missingId));
        assertThrows(EntityNotFoundException.class, () -> pollService.getPollsByGroupId(missingId));

        CreatePollRequest createReq = new CreatePollRequest();
        createReq.setQuestion("Missing ref poll");
        createReq.setDescription("Desc");
        assertThrows(EntityNotFoundException.class, () -> pollService.createPoll(missingId, missingId, createReq));

        UpdatePollRequest updateReq = new UpdatePollRequest();
        updateReq.setQuestion("Missing update poll");
        updateReq.setDescription("Desc");
        assertThrows(EntityNotFoundException.class, () -> pollService.updatePoll(missingId, updateReq));

        assertThrows(EntityNotFoundException.class, () -> pollService.deletePoll(missingId));
        assertThrows(EntityNotFoundException.class, () -> pollService.createPollOption(missingId, "Option"));
        assertThrows(EntityNotFoundException.class, () -> pollService.getPollOptions(missingId));
        assertThrows(EntityNotFoundException.class, () -> pollService.updatePollOption(missingId, "New Option"));
        assertThrows(EntityNotFoundException.class, () -> pollService.deletePollOption(missingId));
        assertThrows(EntityNotFoundException.class, () -> pollService.castVote(missingId, missingId));
        assertThrows(EntityNotFoundException.class, () -> pollService.removeVote(missingId, missingId));
        assertThrows(EntityNotFoundException.class, () -> pollService.getVotesForOption(missingId));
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

    private void deleteOptionQuietly(Long optionId) {
        if (optionId != null && pollOptionRepository.existsById(optionId)) {
            pollService.deletePollOption(optionId);
        }
    }

    private void deletePollQuietly(Long pollId) {
        if (pollId != null && pollRepository.existsById(pollId)) {
            pollService.deletePoll(pollId);
        }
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