package project.websocket;

import java.io.IOException;
import java.util.Hashtable;
import java.util.List;
import java.util.Map;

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

@ServerEndpoint("/chat/lobby/{username}")
@Component
public class GameChatServer2 {

    // For autowiring in a ServerEndpoint
    private static ChatMessageRepository chatMessageRepository;

    @Autowired
    public void setChatMessageRepository(ChatMessageRepository repo) {
        GameChatServer2.chatMessageRepository = repo;
    }

    // Store all socket session and their corresponding username
    private static Map<Session, String> sessionUsernameMap = new Hashtable<>();
    private static Map<String, Session> usernameSessionMap = new Hashtable<>();

    // Server side logger
    private final Logger logger = LoggerFactory.getLogger(GameChatServer2.class);

    @OnOpen
    public void onOpen(Session session, @PathParam("username") String username) throws IOException {
        logger.info("[onOpen] Lobby Chat: User: " + username);

        // Handle duplicate username
        if (usernameSessionMap.containsKey(username)) {
            session.getBasicRemote().sendText("Username already exists in lobby chat");
            session.close();
            return;
        }

        // Store session mapping
        sessionUsernameMap.put(session, username);
        usernameSessionMap.put(username, session);

        // Welcome message
        sendMessageToUser(username, "Welcome to the lobby chat, " + username);

        // Broadcast user joined
        broadcast("User: " + username + " has joined the lobby chat");
    }

    @OnMessage
    public void onMessage(Session session, String message) throws IOException {
        String username = sessionUsernameMap.get(session);
        logger.info("[onMessage] Lobby Chat: User: " + username + ", Message: " + message);

        // Store message for lobby (using game ID 0 for lobby)
        storeMessage(0L, username, message);

        // Handle direct messages
        if (message.startsWith("@")) {
            String[] split = message.split("\\s+", 2);
            if (split.length > 1) {
                String targetUser = split[0].substring(1);
                String msg = split[1];

                if (usernameSessionMap.containsKey(targetUser)) {
                    sendMessageToUser(targetUser, "[DM from " + username + "]: " + msg);
                    sendMessageToUser(username, "[DM to " + targetUser + "]: " + msg);
                } else {
                    sendMessageToUser(username, "User " + targetUser + " is not in the lobby");
                }
            }
        } else {
            // Regular broadcast
            broadcast(username + ": " + message);
        }
    }

    @OnClose
    public void onClose(Session session) throws IOException {
        String username = sessionUsernameMap.get(session);
        logger.info("[onClose] Lobby Chat: User: " + username);

        // Clean up session
        sessionUsernameMap.remove(session);
        usernameSessionMap.remove(username);

        // Broadcast user left
        broadcast("User: " + username + " has left the lobby chat");
    }

    @OnError
    public void onError(Session session, Throwable throwable) {
        String username = sessionUsernameMap.get(session);
        logger.error("[onError] Lobby Chat: User: " + username + ", Error: " + throwable.getMessage());
    }

    // Store message in database (game ID 0 represents lobby)
    private void storeMessage(Long gameId, String sender, String content) {
        try {
            ChatMessageEntity message = new ChatMessageEntity(gameId, sender, content);
            chatMessageRepository.save(message);
        } catch (Exception e) {
            logger.error("[Database Error] Failed to store message: " + e.getMessage());
        }
    }

    // Send message to specific user
    private void sendMessageToUser(String username, String message) {
        try {
            Session session = usernameSessionMap.get(username);
            if (session != null && session.isOpen()) {
                session.getBasicRemote().sendText(message);
            }
        } catch (IOException e) {
            logger.error("[SendMessage Error] " + e.getMessage());
        }
    }

    // Broadcast to all lobby users
    private void broadcast(String message) {
        sessionUsernameMap.forEach((session, username) -> {
            try {
                if (session.isOpen()) {
                    session.getBasicRemote().sendText(message);
                }
            } catch (IOException e) {
                logger.error("[Broadcast Error] " + e.getMessage());
            }
        });
    }
}