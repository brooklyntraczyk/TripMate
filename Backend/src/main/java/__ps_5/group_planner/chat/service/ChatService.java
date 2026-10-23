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
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ChatService {
    private final ChatRepository chatRepository;
    private final MessageRepository messageRepository;
    private final AccountRepository accountRepository;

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

    private ChatDto toChatDto(Chat chat) {
        ChatDto dto = new ChatDto();
        dto.setId(chat.getId());
        dto.setType(chat.getType());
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