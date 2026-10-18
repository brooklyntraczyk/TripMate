package __ps_5.group_planner.annoucements.socket;

import __ps_5.group_planner.annoucements.entity.Announcement;
import __ps_5.group_planner.annoucements.repository.AnnouncementRepository;
import __ps_5.group_planner.config.WebSocketAuthConfigurator;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.websocket.*;
import jakarta.websocket.server.ServerEndpoint;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;

import java.io.IOException;
import java.util.Hashtable;
import java.util.List;
import java.util.Map;

@Controller
@ServerEndpoint(value = "/announcements", configurator = WebSocketAuthConfigurator.class)
public class AnnouncementSocket {

    private static Map<Session, String> sessionUsernameMap = new Hashtable<>();
    private static Map<String, Session> usernameSessionMap = new Hashtable<>();
    private final Logger logger = LoggerFactory.getLogger(AnnouncementSocket.class);
    private static final ObjectMapper objectMapper = new ObjectMapper()
            .registerModule(new com.fasterxml.jackson.datatype.jsr310.JavaTimeModule());

    @OnOpen
    public void onOpen(Session session) throws IOException {
        // Retrieve username and repository safely from session properties set by configurator
        String username = (String) session.getUserProperties().get("username");
        AnnouncementRepository repo = (AnnouncementRepository) session.getUserProperties().get("announcementRepository");

        sessionUsernameMap.put(session, username);
        usernameSessionMap.put(username, session);
        logger.info("User connected to Announcements: " + username);

        // Send past announcements history
        String historyJson = getAnnouncementHistory(repo);
        session.getBasicRemote().sendText(historyJson);
    }

    @OnMessage
    public void onMessage(Session session, String message) {
        String username = sessionUsernameMap.get(session);
        logger.info("Received message from " + username + " (Ignored as announcements are read-only)");
    }

    @OnClose
    public void onClose(Session session) {
        String username = sessionUsernameMap.get(session);
        if (username != null) {
            sessionUsernameMap.remove(session);
            usernameSessionMap.remove(username);
            logger.info("User disconnected: " + username);
        }
    }

    @OnError
    public void onError(Session session, Throwable throwable) {
        logger.error("WebSocket error", throwable);
    }

    private String getAnnouncementHistory(AnnouncementRepository repo) {
        try {
            List<Announcement> announcements = repo.findAll();
            return objectMapper.writeValueAsString(Map.of(
                    "action", "HISTORY",
                    "data", announcements
            ));
        } catch (Exception e) {
            logger.error("Error fetching announcement history", e);
            return "{\"action\":\"HISTORY\",\"data\":[]}";
        }
    }

    public static void broadcastToAll(Object payload) {
        try {
            String jsonMessage = objectMapper.writeValueAsString(payload);

            sessionUsernameMap.forEach((session, username) -> {
                try {
                    session.getBasicRemote().sendText(jsonMessage);
                } catch (IOException e) {
                    e.printStackTrace();
                }
            });
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}