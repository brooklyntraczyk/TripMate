package __ps_5.group_planner.chat.socket;

import __ps_5.group_planner.account.entity.Account;
import __ps_5.group_planner.account.repository.AccountRepository;
import __ps_5.group_planner.chat.entity.Message;
import __ps_5.group_planner.chat.repository.ChatRepository;
import __ps_5.group_planner.chat.repository.MessageRepository;
import __ps_5.group_planner.config.WebSocketAuthConfigurator;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.websocket.CloseReason;
import jakarta.websocket.OnClose;
import jakarta.websocket.OnError;
import jakarta.websocket.OnMessage;
import jakarta.websocket.OnOpen;
import jakarta.websocket.Session;
import jakarta.websocket.server.PathParam;
import jakarta.websocket.server.ServerEndpoint;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@Component
@ServerEndpoint(value = "/chat/{chatId}/{userId}", configurator = WebSocketAuthConfigurator.class)
public class ChatSocket {
    // Spring doesn't inject into WebSocket endpoint objects, so the repositories are static
    private static ChatRepository chatRepository;
    private static MessageRepository messageRepository;
    private static AccountRepository accountRepository;

    private static final Map<Long, Set<Session>> chatSessions = new ConcurrentHashMap<>();
    private static final ObjectMapper objectMapper = new ObjectMapper();
    private static final Logger logger = LoggerFactory.getLogger(ChatSocket.class);

    @Autowired
    public void setRepositories(ChatRepository chats, MessageRepository messages, AccountRepository accounts) {
        chatRepository = chats;
        messageRepository = messages;
        accountRepository = accounts;
    }

    @OnOpen
    public void onOpen(Session session,
                       @PathParam("chatId") Long chatId,
                       @PathParam("userId") Long userId) throws IOException {
        // the username comes from the JWT that WebSocketAuthConfigurator already validated
        String tokenUsername = (String) session.getUserProperties().get("username");
        Account account = accountRepository.findById(userId).orElse(null);

        boolean validUser = account != null && account.getUsername().equals(tokenUsername);
        if (!validUser || !chatRepository.existsByIdAndParticipantsId(chatId, userId)) {
            session.close(new CloseReason(CloseReason.CloseCodes.VIOLATED_POLICY, "Not a participant of this chat"));
            return;
        }

        chatSessions.computeIfAbsent(chatId, k -> ConcurrentHashMap.newKeySet()).add(session);
        logger.info("{} joined chat {}", tokenUsername, chatId);
    }

    @OnMessage
    public void onMessage(Session session, String content,
                          @PathParam("chatId") Long chatId,
                          @PathParam("userId") Long userId) throws IOException {
        Set<Session> sessions = chatSessions.get(chatId);
        if (sessions == null || !sessions.contains(session)) {
            return; // this session was rejected in onOpen
        }

        Account sender = accountRepository.findById(userId).orElse(null);
        if (sender == null || content == null || content.isBlank()) {
            return;
        }

        Message message = new Message();
        message.setChat(chatRepository.getReferenceById(chatId));
        message.setSender(sender);
        message.setContent(content);
        message.setTimestamp(LocalDateTime.now());
        Message saved = messageRepository.save(message);

        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("messageId", saved.getId());
        payload.put("chatId", chatId);
        payload.put("senderId", sender.getId());
        payload.put("username", sender.getUsername());
        payload.put("content", saved.getContent());
        payload.put("timestamp", saved.getTimestamp().toString());
        String json = objectMapper.writeValueAsString(payload);

        for (Session s : sessions) {
            if (s.isOpen()) {
                s.getBasicRemote().sendText(json);
            }
        }
    }

    @OnClose
    public void onClose(Session session, @PathParam("chatId") Long chatId) {
        Set<Session> sessions = chatSessions.get(chatId);
        if (sessions != null) {
            sessions.remove(session);
        }
    }

    @OnError
    public void onError(Session session, Throwable throwable) {
        logger.error("Chat WebSocket error", throwable);
    }
}