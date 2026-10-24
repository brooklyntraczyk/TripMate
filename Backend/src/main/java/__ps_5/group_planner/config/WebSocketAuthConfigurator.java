package __ps_5.group_planner.config;

import __ps_5.group_planner.account.security.jwt.JwtUtils;
import __ps_5.group_planner.annoucements.repository.AnnouncementRepository;
import jakarta.websocket.HandshakeResponse;
import jakarta.websocket.server.HandshakeRequest;
import jakarta.websocket.server.ServerEndpointConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

@Component
public class WebSocketAuthConfigurator extends ServerEndpointConfig.Configurator {
    private static JwtUtils jwtUtils;
    private static AnnouncementRepository announcementRepository;
    private static final Logger logger = LoggerFactory.getLogger(WebSocketAuthConfigurator.class);

    @Autowired
    public void setJwtUtils(JwtUtils utils) {
        jwtUtils = utils;
    }

    @Autowired
    public void setAnnouncementRepository(AnnouncementRepository repo) {
        announcementRepository = repo;
    }

    @Override
    public void modifyHandshake(ServerEndpointConfig sec, HandshakeRequest request, HandshakeResponse response) {
        // Log the entire request URI to verify query parameters are present
        logger.info("WebSocket Handshake URI: " + request.getRequestURI());

        Map<String, List<String>> params = request.getParameterMap();
        List<String> tokenList = params.get("token");

        if (tokenList != null && !tokenList.isEmpty()) {
            String token = tokenList.get(0);
            logger.info("Extracted Token from handshake: " + token);
            try {
                boolean isValid = jwtUtils.validateToken(token);
                logger.info("Token validation result: " + isValid);

                if (isValid) {
                    String username = jwtUtils.getUsernameFromJwtToken(token);
                    logger.info("Authenticated WebSocket user: " + username);

                    sec.getUserProperties().put("username", username);
                    sec.getUserProperties().put("announcementRepository", announcementRepository);
                    return;
                }
            } catch (Exception e) {
                logger.error("Exception during token validation in handshake", e);
            }
        } else {
            logger.warn("No 'token' parameter found in WebSocket handshake request!");
        }

        throw new SecurityException("Unauthorized WebSocket Connection: Invalid or missing JWT token.");
    }
}