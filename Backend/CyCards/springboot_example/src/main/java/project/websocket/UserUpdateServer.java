// New WebSocket endpoint to broadcast user updates
package project.websocket;

import jakarta.websocket.OnClose;
import jakarta.websocket.OnError;
import jakarta.websocket.OnMessage;
import jakarta.websocket.OnOpen;
import jakarta.websocket.Session;
import jakarta.websocket.server.ServerEndpoint;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@ServerEndpoint("/user-updates")
@Component
public class UserUpdateServer {

    private static final Set<Session> sessions = ConcurrentHashMap.newKeySet();
    private static final Logger logger = LoggerFactory.getLogger(UserUpdateServer.class);

    @OnOpen
    public void onOpen(Session session) {
        sessions.add(session);
        logger.info("[UserUpdate WS] Session opened: " + session.getId());
    }

    @OnClose
    public void onClose(Session session) {
        sessions.remove(session);
        logger.info("[UserUpdate WS] Session closed: " + session.getId());
    }

    @OnMessage
    public void onMessage(Session session, String message) {
        // Not expecting messages from clients
        logger.info("[UserUpdate WS] Received: " + message);
    }

    @OnError
    public void onError(Session session, Throwable throwable) {
        logger.error("[UserUpdate WS] Error: " + throwable.getMessage());
    }

    public static void broadcastUpdate(String json) {
        for (Session session : sessions) {
            if (session.isOpen()) {
                try {
                    session.getBasicRemote().sendText(json);
                } catch (IOException e) {
                    logger.error("[UserUpdate WS] Broadcast error: " + e.getMessage());
                }
            }
        }
    }
}
