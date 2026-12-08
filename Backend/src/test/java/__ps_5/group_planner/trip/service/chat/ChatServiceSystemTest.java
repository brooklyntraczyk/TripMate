package __ps_5.group_planner.trip.service.chat;

import __ps_5.group_planner.account.entity.Account;
import __ps_5.group_planner.account.repository.AccountRepository;
import __ps_5.group_planner.chat.dto.ChatDto;
import __ps_5.group_planner.chat.dto.MessageDto;
import __ps_5.group_planner.chat.entity.Chat;
import __ps_5.group_planner.chat.entity.Message;
import __ps_5.group_planner.chat.enums.ChatType;
import __ps_5.group_planner.chat.repository.ChatRepository;
import __ps_5.group_planner.chat.repository.MessageRepository;
import __ps_5.group_planner.chat.service.ChatService;
import __ps_5.group_planner.group.repository.TripGroupRepository;
import __ps_5.group_planner.group.request.CreateTripGroupRequest;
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

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;

import static io.restassured.RestAssured.given;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class ChatServiceSystemTest {

    private static final AtomicInteger SEQ = new AtomicInteger(1);
    private static final String RUN_ID = UUID.randomUUID().toString().substring(0, 8);

    @Autowired
    private ChatService chatService;

    @Autowired
    private ChatRepository chatRepository;

    @Autowired
    private MessageRepository messageRepository;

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
    void whenCreatingDirectChats_thenSameChatIsReusedAndRulesAreEnforced() throws JSONException {
        String aliceName = uniqueName("svcChatA");
        String bobName = uniqueName("svcChatB");
        jwtHelper.obtainJwt(aliceName);
        jwtHelper.obtainJwt(bobName);
        Account alice = accountRepository.findByUsername(aliceName).orElseThrow();
        Account bob = accountRepository.findByUsername(bobName).orElseThrow();
        Long chatId = null;

        try {
            ChatDto first = chatService.createDirectChat(alice.getId(), bobName);
            chatId = first.getId();
            assertEquals(ChatType.DIRECT, first.getType());
            assertTrue(first.getParticipants().containsAll(List.of(aliceName, bobName)));

            // the other side asking for the same chat gets the same one
            ChatDto fromBob = chatService.createDirectChat(bob.getId(), aliceName);
            assertEquals(chatId, fromBob.getId());

            assertThrows(IllegalArgumentException.class, () -> chatService.createDirectChat(alice.getId(), aliceName));
            assertThrows(EntityNotFoundException.class, () -> chatService.createDirectChat(alice.getId(), uniqueName("ghost")));
            assertThrows(EntityNotFoundException.class, () -> chatService.createDirectChat(999999999L, bobName));

            assertTrue(chatService.getChatsForUser(alice.getId()).stream().anyMatch(c -> c.getId().equals(first.getId())));
        } finally {
            deleteChatQuietly(chatId);
        }
    }

    // Test Origin: AI-Assisted (Tool: Claude Sonnet 5.5 on Claude Code)
    @Test
    void whenManagingGroupChat_thenMembersCanBeAddedAndLeaveAndEmptyChatIsDeleted() throws JSONException {
        String aliceName = uniqueName("svcGrpA");
        String bobName = uniqueName("svcGrpB");
        String carolName = uniqueName("svcGrpC");
        jwtHelper.obtainJwt(aliceName);
        jwtHelper.obtainJwt(bobName);
        jwtHelper.obtainJwt(carolName);
        Account alice = accountRepository.findByUsername(aliceName).orElseThrow();
        Account bob = accountRepository.findByUsername(bobName).orElseThrow();
        Account carol = accountRepository.findByUsername(carolName).orElseThrow();
        Long chatId = null;

        try {
            ChatDto created = chatService.createGroupChat(alice.getId(), "  Friends  ", List.of(bobName, bobName));
            chatId = created.getId();
            assertEquals("Friends", created.getName());
            assertEquals(2, created.getParticipants().size());

            assertThrows(IllegalArgumentException.class, () -> chatService.createGroupChat(alice.getId(), "Solo", List.of(aliceName)));
            assertThrows(EntityNotFoundException.class,
                    () -> chatService.createGroupChat(alice.getId(), "Ghosts", List.of(uniqueName("ghost"))));

            ChatDto added = chatService.addParticipant(created.getId(), alice.getId(), carolName);
            assertTrue(added.getParticipants().contains(carolName));
            final Long id = created.getId();
            assertThrows(IllegalArgumentException.class, () -> chatService.addParticipant(id, alice.getId(), carolName));
            assertThrows(AccessDeniedException.class, () -> chatService.addParticipant(id, 999999999L, bobName));
            assertThrows(EntityNotFoundException.class, () -> chatService.addParticipant(999999999L, alice.getId(), bobName));

            chatService.leaveChat(id, carol.getId());
            chatService.leaveChat(id, bob.getId());
            assertTrue(chatRepository.existsById(id));
            assertThrows(AccessDeniedException.class, () -> chatService.leaveChat(id, carol.getId()));

            chatService.leaveChat(id, alice.getId());
            assertFalse(chatRepository.existsById(id), "chat is deleted once the last member leaves");
        } finally {
            deleteChatQuietly(chatId);
        }
    }

    // Test Origin: AI-Assisted (Tool: Claude Sonnet 5.5 on Claude Code)
    @Test
    void whenMessagesAreEditedAndDeleted_thenOnlySenderIsAllowedAndHistoryIsOrdered() throws JSONException {
        String aliceName = uniqueName("svcMsgA");
        String bobName = uniqueName("svcMsgB");
        String outsiderName = uniqueName("svcMsgO");
        jwtHelper.obtainJwt(aliceName);
        jwtHelper.obtainJwt(bobName);
        jwtHelper.obtainJwt(outsiderName);
        Account alice = accountRepository.findByUsername(aliceName).orElseThrow();
        Account bob = accountRepository.findByUsername(bobName).orElseThrow();
        Account outsider = accountRepository.findByUsername(outsiderName).orElseThrow();
        Long chatId = chatService.createDirectChat(alice.getId(), bobName).getId();

        try {
            long second = saveMessage(chatId, bob, "second", LocalDateTime.of(2026, 12, 5, 10, 5));
            long first = saveMessage(chatId, alice, "first", LocalDateTime.of(2026, 12, 5, 10, 0));

            List<MessageDto> history = chatService.getMessageHistory(chatId, bob.getId());
            assertEquals(List.of(first, second), history.stream().map(MessageDto::getMessageId).toList());
            assertEquals(aliceName, history.get(0).getUsername());
            assertThrows(AccessDeniedException.class, () -> chatService.getMessageHistory(chatId, outsider.getId()));
            assertThrows(EntityNotFoundException.class, () -> chatService.getMessageHistory(999999999L, alice.getId()));

            assertThrows(AccessDeniedException.class, () -> chatService.editMessage(first, bob.getId(), "hacked"));
            assertThrows(AccessDeniedException.class, () -> chatService.deleteMessage(first, bob.getId()));
            assertEquals("first", messageRepository.findById(first).orElseThrow().getContent());

            MessageDto edited = chatService.editMessage(first, alice.getId(), "first (edited)");
            assertEquals("first (edited)", edited.getContent());
            assertEquals("first (edited)", messageRepository.findById(first).orElseThrow().getContent());

            chatService.deleteMessage(first, alice.getId());
            assertFalse(messageRepository.findById(first).isPresent());
            assertThrows(EntityNotFoundException.class, () -> chatService.deleteMessage(first, alice.getId()));
            assertThrows(EntityNotFoundException.class, () -> chatService.editMessage(first, alice.getId(), "gone"));
        } finally {
            deleteChatQuietly(chatId);
        }
    }

    // Test Origin: AI-Assisted (Tool: Claude Sonnet 5.5 on Claude Code)
    @Test
    void whenTripGroupChatIsRequested_thenParticipantsFollowGroupAndDeletingGroupChatWorks() throws JSONException {
        String ownerName = uniqueName("svcTripOwner");
        String ownerToken = jwtHelper.obtainJwt(ownerName);
        String outsiderName = uniqueName("svcTripOut");
        jwtHelper.obtainJwt(outsiderName);
        Account owner = accountRepository.findByUsername(ownerName).orElseThrow();
        Account outsider = accountRepository.findByUsername(outsiderName).orElseThrow();
        long groupId = createGroup(ownerToken, uniqueName("Svc Chat Group"), "SCG-" + RUN_ID + "-" + SEQ.getAndIncrement());

        try {
            ChatDto first = chatService.getOrCreateTripGroupChat(owner.getId(), groupId);
            assertEquals(groupId, first.getGroupId());
            assertTrue(first.getParticipants().contains(ownerName));

            ChatDto again = chatService.getOrCreateTripGroupChat(owner.getId(), groupId);
            assertEquals(first.getId(), again.getId());

            assertThrows(AccessDeniedException.class, () -> chatService.getOrCreateTripGroupChat(outsider.getId(), groupId));
            assertThrows(EntityNotFoundException.class, () -> chatService.getOrCreateTripGroupChat(owner.getId(), 999999999L));

            chatService.deleteChatForGroup(groupId);
            assertFalse(chatRepository.existsById(first.getId()));
            // deleting again, when no chat exists, is a harmless no-op
            chatService.deleteChatForGroup(groupId);
        } finally {
            deleteGroupQuietly(ownerToken, groupId);
        }
    }

    private String uniqueName(String prefix) {
        return prefix + "_" + RUN_ID + "_" + SEQ.getAndIncrement();
    }

    private long saveMessage(Long chatId, Account sender, String content, LocalDateTime timestamp) {
        Chat chat = chatRepository.findById(chatId).orElseThrow();
        Message message = new Message();
        message.setChat(chat);
        message.setSender(sender);
        message.setContent(content);
        message.setTimestamp(timestamp);
        return messageRepository.save(message).getId();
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

    private void deleteChatQuietly(Long chatId) {
        if (chatId != null && chatRepository.existsById(chatId)) {
            messageRepository.deleteAll(messageRepository.findAll().stream()
                    .filter(m -> m.getChat() != null && m.getChat().getId().equals(chatId))
                    .toList());
            chatRepository.deleteById(chatId);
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
