package project.websocket;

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
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@ServerEndpoint("/chat/lobby/{username}")
@Component
public class GameChatServer2 {

    private static ChatMessageRepository chatMessageRepository;

    @Autowired
    public void setChatMessageRepository(ChatMessageRepository repo) {
        GameChatServer2.chatMessageRepository = repo;
    }

    private static Map<Session, String> sessionUsernameMap = new ConcurrentHashMap<>();
    private static Map<String, Session> usernameSessionMap = new ConcurrentHashMap<>();

    private final Logger logger = LoggerFactory.getLogger(GameChatServer2.class);

    @OnOpen
    public void onOpen(Session session, @PathParam("username") String username) throws IOException {
        if (username == null || username.trim().isEmpty()) {
            logger.warn("Attempt to connect to lobby chat with empty username. Session ID: {}", session.getId());
            try {
                session.getBasicRemote().sendText("System: Username cannot be empty.");
                session.close();
            } catch (IOException e) {
                logger.error("Error closing session for empty username: {}", e.getMessage());
            }
            return;
        }

        if (usernameSessionMap.containsKey(username)) {
            logger.warn("User {} tried to connect to lobby chat but username already exists. Session ID: {}", username, session.getId());
            try {
                session.getBasicRemote().sendText("System: Username '" + username + "' is already in use in the lobby chat.");
                session.close();
            } catch (IOException e) {
                logger.error("Error closing session for duplicate username {}: {}", username, e.getMessage());
            }
            return;
        }

        sessionUsernameMap.put(session, username);
        usernameSessionMap.put(username, session);

        logger.info("[LOBBY CHAT] User: {} connected with session ID: {}", username, session.getId());
        String welcomeMessage = "System: Welcome to the lobby chat, " + username + "!";
        try {
            session.getBasicRemote().sendText(welcomeMessage);
        } catch (IOException e) {
            logger.error("[LOBBY CHAT] Failed to send welcome message to {}: {}", username, e.getMessage());
        }


        String joinBroadcastMessage = "System: User '" + username + "' has joined the lobby chat.";
        broadcast(joinBroadcastMessage, session);
    }

    @OnMessage
    public void onMessage(Session session, String message) throws IOException {
        String username = sessionUsernameMap.get(session);
        if (username == null) {
            logger.warn("Message received from unknown session (username not found): {}", session.getId());
            return;
        }

        logger.info("[LOBBY CHAT] Message from {}: {}", username, message);

        String broadcastMessage = username + ": " + message;
        broadcast(broadcastMessage, null);
    }

    @OnClose
    public void onClose(Session session) throws IOException {
        String username = sessionUsernameMap.remove(session);
        if (username != null) {
            usernameSessionMap.remove(username);
            logger.info("[LOBBY CHAT] User: {} disconnected.", username);
            String leaveBroadcastMessage = "System: User '" + username + "' has left the lobby chat.";
            broadcast(leaveBroadcastMessage, null);
        } else {
            logger.info("[LOBBY CHAT] Unknown session disconnected: {}", session.getId());
        }
    }

    @OnError
    public void onError(Session session, Throwable throwable) {
        String username = sessionUsernameMap.get(session);
        String sessionId = session != null ? session.getId() : "unknown";
        logger.error("[LOBBY CHAT ERROR] User: {}: {}", (username != null ? username : "session " + sessionId), throwable.getMessage(), throwable);
    }

    private void broadcast(String message, Session excludeSession) {
        sessionUsernameMap.forEach((session, username) -> {
            if (session.isOpen() && (excludeSession == null || !session.getId().equals(excludeSession.getId()))) {
                try {
                    session.getBasicRemote().sendText(message);
                } catch (IOException e) {
                    logger.error("[LOBBY CHAT BROADCAST Exception] Failed to send to user {}: {}", username, e.getMessage());
                }
            }
        });
    }
}