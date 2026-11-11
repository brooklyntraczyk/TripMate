package __ps_5.group_planner.chat.service;

import __ps_5.group_planner.account.entity.Account;
import __ps_5.group_planner.account.repository.AccountRepository;
import __ps_5.group_planner.chat.dto.ChatDto;
import __ps_5.group_planner.chat.dto.MessageDto;
import __ps_5.group_planner.chat.entity.Chat;
import __ps_5.group_planner.chat.entity.Message;
import __ps_5.group_planner.chat.enums.ChatType;
import __ps_5.group_planner.chat.repository.ChatRepository;
import __ps_5.group_planner.chat.repository.MessageRepository;
import __ps_5.group_planner.group.entity.TripGroup;
import __ps_5.group_planner.group.repository.TripGroupRepository;
import __ps_5.group_planner.many_to_many_entities.AccountTripGroup;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ChatService {
    private final ChatRepository chatRepository;
    private final MessageRepository messageRepository;
    private final AccountRepository accountRepository;
    private final TripGroupRepository tripGroupRepository;

    @Transactional
    public List<ChatDto> getChatsForUser(Long accountId) {
        return chatRepository.findByParticipantsId(accountId).stream()
                .map(this::toChatDto)
                .toList();
    }

    @Transactional
    public List<MessageDto> getMessageHistory(Long chatId, Long accountId) {
        if (!chatRepository.existsById(chatId)) {
            throw new EntityNotFoundException("Chat with id " + chatId + " was not found");
        }
        if (!chatRepository.existsByIdAndParticipantsId(chatId, accountId)) {
            throw new AccessDeniedException("You are not a participant of this chat");
        }
        return messageRepository.findByChatIdOrderByTimestampAsc(chatId).stream()
                .map(this::toMessageDto)
                .toList();
    }

    @Transactional
    public ChatDto createDirectChat(Long accountId, String otherUsername) {
        Account me = accountRepository.findById(accountId)
                .orElseThrow(() -> new EntityNotFoundException("Account with id " + accountId + " was not found"));
        Account other = accountRepository.findByUsername(otherUsername)
                .orElseThrow(() -> new EntityNotFoundException("User " + otherUsername + " was not found"));

        if (me.getId().equals(other.getId())) {
            throw new IllegalArgumentException("You cannot start a chat with yourself");
        }

        Chat chat = chatRepository.findDirectChat(ChatType.DIRECT, me.getId(), other.getId())
                .orElseGet(() -> {
                    Chat created = new Chat();
                    created.setType(ChatType.DIRECT);
                    created.getParticipants().add(me);
                    created.getParticipants().add(other);
                    return chatRepository.save(created);
                });
        return toChatDto(chat);
    }


    @Transactional
    public ChatDto createGroupChat(Long accountId, String name, List<String> usernames) {
        Account me = accountRepository.findById(accountId)
                .orElseThrow(() -> new EntityNotFoundException("Account with id " + accountId + " was not found"));

        Chat chat = new Chat();
        chat.setType(ChatType.GROUP);
        chat.setName(name.trim());
        chat.getParticipants().add(me);
        for (String username : usernames.stream().distinct().toList()) {
            Account other = accountRepository.findByUsername(username)
                    .orElseThrow(() -> new EntityNotFoundException("User " + username + " was not found"));
            chat.getParticipants().add(other);
        }
        if (chat.getParticipants().size() < 2) {
            throw new IllegalArgumentException("Add at least one other user to the group chat");
        }
        return toChatDto(chatRepository.save(chat));
    }


    @Transactional
    public ChatDto getOrCreateTripGroupChat(Long accountId, Long groupId) {
        TripGroup group = tripGroupRepository.findById(groupId)
                .orElseThrow(() -> new EntityNotFoundException("Group with id " + groupId + " was not found"));

        Map<Long, Account> members = new LinkedHashMap<>();
        members.put(group.getOwner().getId(), group.getOwner());
        for (AccountTripGroup membership : group.getAccounts()) {
            members.put(membership.getAccount().getId(), membership.getAccount());
        }
        if (!members.containsKey(accountId)) {
            throw new AccessDeniedException("You are not a member of this group");
        }

        Chat chat = chatRepository.findByTripGroupId(groupId).orElseGet(() -> {
            Chat created = new Chat();
            created.setType(ChatType.GROUP);
            created.setTripGroup(group);
            return created;
        });
        chat.setName(group.getGroupName());

        chat.getParticipants().removeIf(a -> !members.containsKey(a.getId()));
        Set<Long> already = chat.getParticipants().stream().map(Account::getId).collect(Collectors.toSet());
        for (Account member : members.values()) {
            if (!already.contains(member.getId())) {
                chat.getParticipants().add(member);
            }
        }
        return toChatDto(chatRepository.save(chat));
    }

    @Transactional
    public ChatDto addParticipant(Long chatId, Long accountId, String username) {
        Chat chat = findEditableGroupChat(chatId, accountId);
        Account newUser = accountRepository.findByUsername(username)
                .orElseThrow(() -> new EntityNotFoundException("User " + username + " was not found"));
        boolean alreadyIn = chat.getParticipants().stream().anyMatch(a -> a.getId().equals(newUser.getId()));
        if (alreadyIn) {
            throw new IllegalArgumentException(username + " is already in this chat");
        }
        chat.getParticipants().add(newUser);
        return toChatDto(chatRepository.save(chat));
    }

    @Transactional
    public void leaveChat(Long chatId, Long accountId) {
        Chat chat = findEditableGroupChat(chatId, accountId);
        chat.getParticipants().removeIf(a -> a.getId().equals(accountId));
        if (chat.getParticipants().isEmpty()) {
            chatRepository.delete(chat);
        } else {
            chatRepository.save(chat);
        }
    }


    @Transactional
    public void deleteChatForGroup(Long groupId) {
        chatRepository.findByTripGroupId(groupId).ifPresent(chatRepository::delete);
    }

    @Transactional
    public MessageDto editMessage(Long messageId, Long accountId, String newContent) {
        Message message = messageRepository.findById(messageId)
                .orElseThrow(() -> new EntityNotFoundException("Message with id " + messageId + " was not found"));
        if (!message.getSender().getId().equals(accountId)) {
            throw new AccessDeniedException("You can only edit your own messages");
        }
        message.setContent(newContent);
        return toMessageDto(messageRepository.save(message));
    }

    @Transactional
    public void deleteMessage(Long messageId, Long accountId) {
        Message message = messageRepository.findById(messageId)
                .orElseThrow(() -> new EntityNotFoundException("Message with id " + messageId + " was not found"));
        if (!message.getSender().getId().equals(accountId)) {
            throw new AccessDeniedException("You can only delete your own messages");
        }
        messageRepository.delete(message);
    }


    private Chat findEditableGroupChat(Long chatId, Long accountId) {
        Chat chat = chatRepository.findById(chatId)
                .orElseThrow(() -> new EntityNotFoundException("Chat with id " + chatId + " was not found"));
        if (!chatRepository.existsByIdAndParticipantsId(chatId, accountId)) {
            throw new AccessDeniedException("You are not a participant of this chat");
        }
        if (chat.getType() != ChatType.GROUP) {
            throw new IllegalArgumentException("This is a direct chat, it has no members to change");
        }
        if (chat.getTripGroup() != null) {
            throw new IllegalArgumentException("This chat follows its trip group's members. Join or leave the group instead");
        }
        return chat;
    }

    private ChatDto toChatDto(Chat chat) {
        ChatDto dto = new ChatDto();
        dto.setId(chat.getId());
        dto.setType(chat.getType());
        dto.setName(chat.getName());
        dto.setGroupId(chat.getTripGroup() == null ? null : chat.getTripGroup().getId());
        dto.setParticipants(chat.getParticipants().stream().map(Account::getUsername).toList());
        return dto;
    }

    private MessageDto toMessageDto(Message message) {
        MessageDto dto = new MessageDto();
        dto.setMessageId(message.getId());
        dto.setChatId(message.getChat().getId());
        dto.setSenderId(message.getSender().getId());
        dto.setUsername(message.getSender().getUsername());
        dto.setContent(message.getContent());
        dto.setTimestamp(message.getTimestamp().toString());
        return dto;
    }
}