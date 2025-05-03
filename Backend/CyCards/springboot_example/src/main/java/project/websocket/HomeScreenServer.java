package project.websocket;

import jakarta.websocket.*;
import jakarta.websocket.server.PathParam;
import jakarta.websocket.server.ServerEndpoint;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@ServerEndpoint("/home/{username}")
@Component
public class HomeScreenServer {

    private static final Map<String, Session> sessions = new ConcurrentHashMap<>();
    private static final Logger logger = LoggerFactory.getLogger(HomeScreenServer.class);  // ✅ Correct type

    @OnOpen
    public void onOpen(Session session, @PathParam("username") String username) {
        sessions.put(username, session);
        logger.info("[HomeWS] Opened session for: {}", username);
    }

    @OnClose
    public void onClose(Session session, @PathParam("username") String username) {
        sessions.remove(username);
        logger.info("[HomeWS] Closed session for: {}", username);
    }

    @OnMessage
    public void onMessage(String message, Session session, @PathParam("username") String username) {
        logger.info("[HomeWS] Received message from {}: {}", username, message);
    }

    @OnError
    public void onError(Session session, Throwable throwable, @PathParam("username") String username) {
        logger.error("[HomeWS] Error for user {}: {}", username, throwable.getMessage());
    }

    public static void sendUpdateToUser(String username, String jsonMessage) {
        Session session = sessions.get(username);
        if (session != null && session.isOpen()) {
            try {
                session.getBasicRemote().sendText(jsonMessage);
            } catch (IOException e) {
                logger.error("Failed to send WebSocket message to {}: {}", username, e.getMessage());
            }
        }
    }
}
