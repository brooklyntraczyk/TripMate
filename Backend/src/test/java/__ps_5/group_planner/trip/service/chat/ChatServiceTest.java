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
import __ps_5.group_planner.group.entity.TripGroup;
import __ps_5.group_planner.group.repository.TripGroupRepository;
import __ps_5.group_planner.many_to_many_entities.AccountTripGroup;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ChatServiceTest {

    @Mock
    private ChatRepository chatRepository;

    @Mock
    private MessageRepository messageRepository;

    @Mock
    private AccountRepository accountRepository;

    @Mock
    private TripGroupRepository tripGroupRepository;

    @InjectMocks
    private ChatService chatService;

    private Account alice;
    private Account bob;
    private Account carol;
    private Chat groupChat;

    @BeforeEach
    void setUp() {
        alice = account(1L, "alice");
        bob = account(2L, "bob");
        carol = account(3L, "carol");

        groupChat = new Chat();
        groupChat.setId(50L);
        groupChat.setType(ChatType.GROUP);
        groupChat.setName("Crew");
        groupChat.getParticipants().add(alice);
        groupChat.getParticipants().add(bob);
    }

    private Account account(Long id, String username) {
        Account account = new Account();
        account.setId(id);
        account.setUsername(username);
        return account;
    }

    private Message message(Long id, Account sender, String content) {
        Message message = new Message();
        message.setId(id);
        message.setChat(groupChat);
        message.setSender(sender);
        message.setContent(content);
        message.setTimestamp(LocalDateTime.of(2026, 12, 5, 10, 0));
        return message;
    }

    @Test
    void whenGetChatsForUser_thenEveryChatIsMappedWithParticipantNames() {
        when(chatRepository.findByParticipantsId(1L)).thenReturn(List.of(groupChat));

        List<ChatDto> result = chatService.getChatsForUser(1L);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getId()).isEqualTo(50L);
        assertThat(result.get(0).getType()).isEqualTo(ChatType.GROUP);
        assertThat(result.get(0).getName()).isEqualTo("Crew");
        assertThat(result.get(0).getParticipants()).containsExactlyInAnyOrder("alice", "bob");
        assertThat(result.get(0).getGroupId()).isNull();
    }

    @Test
    void whenGetChatsForUserWithNoChats_thenReturnEmptyList() {
        when(chatRepository.findByParticipantsId(9L)).thenReturn(List.of());

        assertThat(chatService.getChatsForUser(9L)).isEmpty();
    }

    @Test
    void whenGetMessageHistory_thenMessagesAreMappedInRepositoryOrder() {
        when(chatRepository.existsById(50L)).thenReturn(true);
        when(chatRepository.existsByIdAndParticipantsId(50L, 1L)).thenReturn(true);
        when(messageRepository.findByChatIdOrderByTimestampAsc(50L))
                .thenReturn(List.of(message(1L, alice, "hi"), message(2L, bob, "hello")));

        List<MessageDto> result = chatService.getMessageHistory(50L, 1L);

        assertThat(result).extracting(MessageDto::getContent).containsExactly("hi", "hello");
        assertThat(result.get(0).getUsername()).isEqualTo("alice");
        assertThat(result.get(0).getSenderId()).isEqualTo(1L);
        assertThat(result.get(0).getChatId()).isEqualTo(50L);
        assertThat(result.get(0).getTimestamp()).isEqualTo("2026-12-05T10:00");
    }

    @Test
    void whenGetMessageHistoryForUnknownChat_thenThrowEntityNotFound() {
        when(chatRepository.existsById(99L)).thenReturn(false);

        assertThatThrownBy(() -> chatService.getMessageHistory(99L, 1L))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessage("Chat with id 99 was not found");
    }

    @Test
    void whenGetMessageHistoryAsNonParticipant_thenThrowAccessDenied() {
        when(chatRepository.existsById(50L)).thenReturn(true);
        when(chatRepository.existsByIdAndParticipantsId(50L, 3L)).thenReturn(false);

        assertThatThrownBy(() -> chatService.getMessageHistory(50L, 3L))
                .isInstanceOf(AccessDeniedException.class)
                .hasMessage("You are not a participant of this chat");

        verify(messageRepository, never()).findByChatIdOrderByTimestampAsc(any());
    }

    @Test
    void whenCreateDirectChatAndNoneExists_thenNewDirectChatIsSaved() {
        when(accountRepository.findById(1L)).thenReturn(Optional.of(alice));
        when(accountRepository.findByUsername("bob")).thenReturn(Optional.of(bob));
        when(chatRepository.findDirectChat(ChatType.DIRECT, 1L, 2L)).thenReturn(Optional.empty());
        when(chatRepository.save(any(Chat.class))).thenAnswer(inv -> {
            Chat saved = inv.getArgument(0);
            saved.setId(60L);
            return saved;
        });

        ChatDto result = chatService.createDirectChat(1L, "bob");

        assertThat(result.getId()).isEqualTo(60L);
        assertThat(result.getType()).isEqualTo(ChatType.DIRECT);
        assertThat(result.getParticipants()).containsExactlyInAnyOrder("alice", "bob");
    }

    @Test
    void whenCreateDirectChatAndOneExists_thenExistingChatIsReturnedWithoutSaving() {
        Chat existing = new Chat();
        existing.setId(61L);
        existing.setType(ChatType.DIRECT);
        existing.getParticipants().add(alice);
        existing.getParticipants().add(bob);
        when(accountRepository.findById(1L)).thenReturn(Optional.of(alice));
        when(accountRepository.findByUsername("bob")).thenReturn(Optional.of(bob));
        when(chatRepository.findDirectChat(ChatType.DIRECT, 1L, 2L)).thenReturn(Optional.of(existing));

        ChatDto result = chatService.createDirectChat(1L, "bob");

        assertThat(result.getId()).isEqualTo(61L);
        verify(chatRepository, never()).save(any());
    }

    @Test
    void whenCreateDirectChatWithYourself_thenThrowIllegalArgument() {
        when(accountRepository.findById(1L)).thenReturn(Optional.of(alice));
        when(accountRepository.findByUsername("alice")).thenReturn(Optional.of(alice));

        assertThatThrownBy(() -> chatService.createDirectChat(1L, "alice"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("You cannot start a chat with yourself");

        verify(chatRepository, never()).save(any());
    }

    @Test
    void whenCreateDirectChatWithUnknownUser_thenThrowEntityNotFound() {
        when(accountRepository.findById(1L)).thenReturn(Optional.of(alice));
        when(accountRepository.findByUsername("ghost")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> chatService.createDirectChat(1L, "ghost"))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessage("User ghost was not found");
    }

    @Test
    void whenCreateDirectChatForUnknownCaller_thenThrowEntityNotFound() {
        when(accountRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> chatService.createDirectChat(99L, "bob"))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessage("Account with id 99 was not found");
    }

    @Test
    void whenCreateGroupChat_thenNameIsTrimmedAndParticipantsAreAdded() {
        when(accountRepository.findById(1L)).thenReturn(Optional.of(alice));
        when(accountRepository.findByUsername("bob")).thenReturn(Optional.of(bob));
        when(accountRepository.findByUsername("carol")).thenReturn(Optional.of(carol));
        when(chatRepository.save(any(Chat.class))).thenAnswer(inv -> inv.getArgument(0));

        ChatDto result = chatService.createGroupChat(1L, "  Road trip  ", List.of("bob", "carol"));

        assertThat(result.getType()).isEqualTo(ChatType.GROUP);
        assertThat(result.getName()).isEqualTo("Road trip");
        assertThat(result.getParticipants()).containsExactlyInAnyOrder("alice", "bob", "carol");
    }

    @Test
    void whenCreateGroupChatWithDuplicateUsernames_thenEachIsLookedUpOnce() {
        when(accountRepository.findById(1L)).thenReturn(Optional.of(alice));
        when(accountRepository.findByUsername("bob")).thenReturn(Optional.of(bob));
        when(chatRepository.save(any(Chat.class))).thenAnswer(inv -> inv.getArgument(0));

        ChatDto result = chatService.createGroupChat(1L, "Dup", List.of("bob", "bob"));

        assertThat(result.getParticipants()).hasSize(2);
        verify(accountRepository, times(1)).findByUsername("bob");
    }

    @Test
    void whenCreateGroupChatOnlyWithYourself_thenThrowIllegalArgument() {
        when(accountRepository.findById(1L)).thenReturn(Optional.of(alice));
        when(accountRepository.findByUsername("alice")).thenReturn(Optional.of(alice));

        assertThatThrownBy(() -> chatService.createGroupChat(1L, "Solo", List.of("alice")))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Add at least one other user to the group chat");

        verify(chatRepository, never()).save(any());
    }

    @Test
    void whenCreateGroupChatWithUnknownUser_thenThrowEntityNotFound() {
        when(accountRepository.findById(1L)).thenReturn(Optional.of(alice));
        when(accountRepository.findByUsername("ghost")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> chatService.createGroupChat(1L, "Ghosts", List.of("ghost")))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessage("User ghost was not found");
    }

    @Test
    void whenGetOrCreateTripGroupChatAsOwnerAndNoChatYet_thenChatIsCreatedForAllMembers() {
        TripGroup group = new TripGroup();
        group.setId(10L);
        group.setGroupName("Rome Crew");
        group.setOwner(alice);
        AccountTripGroup membership = new AccountTripGroup();
        membership.setAccount(bob);
        group.getAccounts().add(membership);
        when(tripGroupRepository.findById(10L)).thenReturn(Optional.of(group));
        when(chatRepository.findByTripGroupId(10L)).thenReturn(Optional.empty());
        when(chatRepository.save(any(Chat.class))).thenAnswer(inv -> inv.getArgument(0));

        ChatDto result = chatService.getOrCreateTripGroupChat(1L, 10L);

        assertThat(result.getName()).isEqualTo("Rome Crew");
        assertThat(result.getGroupId()).isEqualTo(10L);
        assertThat(result.getParticipants()).containsExactlyInAnyOrder("alice", "bob");
    }

    @Test
    void whenGetOrCreateTripGroupChatAndMembersChanged_thenExMembersAreRemovedAndNewOnesAdded() {
        Chat existing = new Chat();
        existing.setId(70L);
        existing.setType(ChatType.GROUP);
        existing.getParticipants().add(alice);
        existing.getParticipants().add(carol); // carol has since left the group
        TripGroup group = new TripGroup();
        group.setId(10L);
        group.setGroupName("Renamed Crew");
        group.setOwner(alice);
        AccountTripGroup membership = new AccountTripGroup();
        membership.setAccount(bob); // bob joined after the chat was created
        group.getAccounts().add(membership);
        existing.setTripGroup(group);
        when(tripGroupRepository.findById(10L)).thenReturn(Optional.of(group));
        when(chatRepository.findByTripGroupId(10L)).thenReturn(Optional.of(existing));
        when(chatRepository.save(existing)).thenReturn(existing);

        ChatDto result = chatService.getOrCreateTripGroupChat(2L, 10L);

        assertThat(result.getId()).isEqualTo(70L);
        assertThat(result.getName()).isEqualTo("Renamed Crew");
        assertThat(result.getParticipants()).containsExactlyInAnyOrder("alice", "bob");
    }

    @Test
    void whenGetOrCreateTripGroupChatAsNonMember_thenThrowAccessDenied() {
        TripGroup group = new TripGroup();
        group.setId(10L);
        group.setOwner(alice);
        when(tripGroupRepository.findById(10L)).thenReturn(Optional.of(group));

        assertThatThrownBy(() -> chatService.getOrCreateTripGroupChat(3L, 10L))
                .isInstanceOf(AccessDeniedException.class)
                .hasMessage("You are not a member of this group");

        verify(chatRepository, never()).save(any());
    }

    @Test
    void whenGetOrCreateTripGroupChatForUnknownGroup_thenThrowEntityNotFound() {
        when(tripGroupRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> chatService.getOrCreateTripGroupChat(1L, 99L))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessage("Group with id 99 was not found");
    }

    @Test
    void whenAddParticipant_thenNewUserIsAddedAndSaved() {
        when(chatRepository.findById(50L)).thenReturn(Optional.of(groupChat));
        when(chatRepository.existsByIdAndParticipantsId(50L, 1L)).thenReturn(true);
        when(accountRepository.findByUsername("carol")).thenReturn(Optional.of(carol));
        when(chatRepository.save(groupChat)).thenReturn(groupChat);

        ChatDto result = chatService.addParticipant(50L, 1L, "carol");

        assertThat(result.getParticipants()).containsExactlyInAnyOrder("alice", "bob", "carol");
    }

    @Test
    void whenAddParticipantAlreadyInChat_thenThrowIllegalArgument() {
        when(chatRepository.findById(50L)).thenReturn(Optional.of(groupChat));
        when(chatRepository.existsByIdAndParticipantsId(50L, 1L)).thenReturn(true);
        when(accountRepository.findByUsername("bob")).thenReturn(Optional.of(bob));

        assertThatThrownBy(() -> chatService.addParticipant(50L, 1L, "bob"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("bob is already in this chat");

        verify(chatRepository, never()).save(any());
    }

    @Test
    void whenAddParticipantUnknownUser_thenThrowEntityNotFound() {
        when(chatRepository.findById(50L)).thenReturn(Optional.of(groupChat));
        when(chatRepository.existsByIdAndParticipantsId(50L, 1L)).thenReturn(true);
        when(accountRepository.findByUsername("ghost")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> chatService.addParticipant(50L, 1L, "ghost"))
                .isInstanceOf(EntityNotFoundException.class);
    }

    @Test
    void whenAddParticipantToUnknownChat_thenThrowEntityNotFound() {
        when(chatRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> chatService.addParticipant(99L, 1L, "carol"))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessage("Chat with id 99 was not found");
    }

    @Test
    void whenAddParticipantAsNonParticipant_thenThrowAccessDenied() {
        when(chatRepository.findById(50L)).thenReturn(Optional.of(groupChat));
        when(chatRepository.existsByIdAndParticipantsId(50L, 3L)).thenReturn(false);

        assertThatThrownBy(() -> chatService.addParticipant(50L, 3L, "carol"))
                .isInstanceOf(AccessDeniedException.class);
    }

    @Test
    void whenAddParticipantToDirectChat_thenThrowIllegalArgument() {
        Chat direct = new Chat();
        direct.setId(51L);
        direct.setType(ChatType.DIRECT);
        when(chatRepository.findById(51L)).thenReturn(Optional.of(direct));
        when(chatRepository.existsByIdAndParticipantsId(51L, 1L)).thenReturn(true);

        assertThatThrownBy(() -> chatService.addParticipant(51L, 1L, "carol"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("direct chat");
    }

    @Test
    void whenAddParticipantToTripGroupChat_thenThrowIllegalArgument() {
        Chat tripChat = new Chat();
        tripChat.setId(52L);
        tripChat.setType(ChatType.GROUP);
        tripChat.setTripGroup(new TripGroup());
        when(chatRepository.findById(52L)).thenReturn(Optional.of(tripChat));
        when(chatRepository.existsByIdAndParticipantsId(52L, 1L)).thenReturn(true);

        assertThatThrownBy(() -> chatService.addParticipant(52L, 1L, "carol"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("trip group");
    }

    @Test
    void whenLeaveChat_thenOnlyThatParticipantIsRemovedAndChatIsSaved() {
        when(chatRepository.findById(50L)).thenReturn(Optional.of(groupChat));
        when(chatRepository.existsByIdAndParticipantsId(50L, 1L)).thenReturn(true);

        chatService.leaveChat(50L, 1L);

        assertThat(groupChat.getParticipants()).containsExactly(bob);
        verify(chatRepository, times(1)).save(groupChat);
        verify(chatRepository, never()).delete(any());
    }

    @Test
    void whenLastParticipantLeaves_thenChatIsDeleted() {
        groupChat.getParticipants().remove(bob);
        when(chatRepository.findById(50L)).thenReturn(Optional.of(groupChat));
        when(chatRepository.existsByIdAndParticipantsId(50L, 1L)).thenReturn(true);

        chatService.leaveChat(50L, 1L);

        verify(chatRepository, times(1)).delete(groupChat);
        verify(chatRepository, never()).save(any());
    }

    @Test
    void whenLeaveChatAsNonParticipant_thenThrowAccessDenied() {
        when(chatRepository.findById(50L)).thenReturn(Optional.of(groupChat));
        when(chatRepository.existsByIdAndParticipantsId(50L, 3L)).thenReturn(false);

        assertThatThrownBy(() -> chatService.leaveChat(50L, 3L))
                .isInstanceOf(AccessDeniedException.class);
    }

    @Test
    void whenDeleteChatForGroupThatHasChat_thenChatIsDeleted() {
        when(chatRepository.findByTripGroupId(10L)).thenReturn(Optional.of(groupChat));

        chatService.deleteChatForGroup(10L);

        verify(chatRepository, times(1)).delete(groupChat);
    }

    @Test
    void whenDeleteChatForGroupWithoutChat_thenNothingIsDeleted() {
        when(chatRepository.findByTripGroupId(10L)).thenReturn(Optional.empty());

        chatService.deleteChatForGroup(10L);

        verify(chatRepository, never()).delete(any());
    }

    @Test
    void whenEditOwnMessage_thenContentIsUpdated() {
        Message message = message(5L, alice, "old");
        when(messageRepository.findById(5L)).thenReturn(Optional.of(message));
        when(messageRepository.save(message)).thenReturn(message);

        MessageDto result = chatService.editMessage(5L, 1L, "new");

        assertThat(result.getContent()).isEqualTo("new");
        assertThat(result.getMessageId()).isEqualTo(5L);
    }

    @Test
    void whenEditSomeoneElsesMessage_thenThrowAccessDenied() {
        Message message = message(5L, alice, "old");
        when(messageRepository.findById(5L)).thenReturn(Optional.of(message));

        assertThatThrownBy(() -> chatService.editMessage(5L, 2L, "hacked"))
                .isInstanceOf(AccessDeniedException.class)
                .hasMessage("You can only edit your own messages");

        assertThat(message.getContent()).isEqualTo("old");
        verify(messageRepository, never()).save(any());
    }

    @Test
    void whenEditUnknownMessage_thenThrowEntityNotFound() {
        when(messageRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> chatService.editMessage(99L, 1L, "x"))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessage("Message with id 99 was not found");
    }

    @Test
    void whenDeleteOwnMessage_thenMessageIsDeleted() {
        Message message = message(5L, alice, "bye");
        when(messageRepository.findById(5L)).thenReturn(Optional.of(message));

        chatService.deleteMessage(5L, 1L);

        verify(messageRepository, times(1)).delete(message);
    }

    @Test
    void whenDeleteSomeoneElsesMessage_thenThrowAccessDenied() {
        Message message = message(5L, alice, "bye");
        when(messageRepository.findById(5L)).thenReturn(Optional.of(message));

        assertThatThrownBy(() -> chatService.deleteMessage(5L, 2L))
                .isInstanceOf(AccessDeniedException.class)
                .hasMessage("You can only delete your own messages");

        verify(messageRepository, never()).delete(any());
    }

    @Test
    void whenDeleteUnknownMessage_thenThrowEntityNotFound() {
        when(messageRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> chatService.deleteMessage(99L, 1L))
                .isInstanceOf(EntityNotFoundException.class);
    }
}
