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

@ServerEndpoint("/chat/game/{gameId}/{username}")
@Component
public class GameChatServer {

    // For autowiring in a ServerEndpoint
    private static ChatMessageRepository chatMessageRepository;

    @Autowired
    public void setChatMessageRepository(ChatMessageRepository repo) {
        GameChatServer.chatMessageRepository = repo;
    }

    // Store all socket session and their corresponding username
    private static Map<Session, String> sessionUsernameMap = new Hashtable<>();
    private static Map<String, Session> usernameSessionMap = new Hashtable<>();

    // Store game rooms
    private static Map<Session, String> sessionGameMap = new Hashtable<>();
    private static Map<String, Map<String, Session>> gameSessionsMap = new Hashtable<>();

    // Server side logger
    private final Logger logger = LoggerFactory.getLogger(GameChatServer.class);

    @OnOpen
    public void onOpen(Session session,
                       @PathParam("gameId") String gameId,
                       @PathParam("username") String username) throws IOException {

        logger.info("[onOpen] Game: " + gameId + ", User: " + username);

        // Store session-username mapping
        sessionUsernameMap.put(session, username);
        usernameSessionMap.put(username, session);

        // Store session-game mapping
        sessionGameMap.put(session, gameId);

        // Add to game room
        if (!gameSessionsMap.containsKey(gameId)) {
            gameSessionsMap.put(gameId, new Hashtable<>());
        }
        gameSessionsMap.get(gameId).put(username, session);

        // Send welcome message to the user
        sendMessageToUser(username, "Welcome to game " + gameId + ", " + username);

        // Broadcast user joined message
        broadcastToGame(gameId, "User: " + username + " has joined the game chat");

        // Send chat history
        sendChatHistory(username, gameId);
    }

    @OnMessage
    public void onMessage(Session session, String message) throws IOException {
        String username = sessionUsernameMap.get(session);
        String gameId = sessionGameMap.get(session);

        logger.info("[onMessage] Game: " + gameId + ", User: " + username + ", Message: " + message);

        // Direct message to a user using the format "@username <message>"
        if (message.startsWith("@")) {
            String[] split = message.split("\\s+", 2);
            if (split.length > 1) {
                String targetUser = split[0].substring(1);
                String msg = split[1];

                // Check if target user is in the same game
                if (gameSessionsMap.get(gameId).containsKey(targetUser)) {
                    // Store DM in database
                    storeMessage(Long.parseLong(gameId), username, "[DM to " + targetUser + "]: " + msg);

                    sendMessageToUser(targetUser, "[DM from " + username + "]: " + msg);
                    sendMessageToUser(username, "[DM to " + targetUser + "]: " + msg);
                } else {
                    sendMessageToUser(username, "User " + targetUser + " is not in this game");
                }
            }
        } else {
            // Store message in database
            storeMessage(Long.parseLong(gameId), username, message);

            // Broadcast message to all users in the game
            broadcastToGame(gameId, username + ": " + message);
        }
    }

    @OnClose
    public void onClose(Session session) throws IOException {
        String username = sessionUsernameMap.get(session);
        String gameId = sessionGameMap.get(session);

        logger.info("[onClose] Game: " + gameId + ", User: " + username);

        // Remove user from mappings
        sessionUsernameMap.remove(session);
        usernameSessionMap.remove(username);
        sessionGameMap.remove(session);

        if (gameSessionsMap.containsKey(gameId)) {
            gameSessionsMap.get(gameId).remove(username);

            // If game room is empty, remove it
            if (gameSessionsMap.get(gameId).isEmpty()) {
                gameSessionsMap.remove(gameId);
            } else {
                // Store system message that user disconnected
                storeMessage(Long.parseLong(gameId), "System", username + " disconnected");

                // Notify other users that this user has left
                broadcastToGame(gameId, username + " disconnected");
            }
        }
    }

    @OnError
    public void onError(Session session, Throwable throwable) {
        String username = sessionUsernameMap.get(session);
        logger.error("[onError] " + username + ": " + throwable.getMessage());
    }

    // Store message in database
    private void storeMessage(Long gameId, String sender, String content) {
        try {
            ChatMessageEntity message = new ChatMessageEntity(gameId, sender, content);
            chatMessageRepository.save(message);
        } catch (Exception e) {
            logger.error("[Database Error] Failed to store message: " + e.getMessage());
        }
    }

    // Send chat history to user
    private void sendChatHistory(String username, String gameId) {
        try {
            List<ChatMessageEntity> messages = chatMessageRepository.findRecentMessagesByGameId(Long.parseLong(gameId));
            if (messages != null && !messages.isEmpty()) {
                sendMessageToUser(username, "---Chat History---");
                for (int i = messages.size() - 1; i >= 0; i--) {
                    ChatMessageEntity msg = messages.get(i);
                    sendMessageToUser(username, msg.getSender() + ": " + msg.getContent());
                }
                sendMessageToUser(username, "---End of History---");
            }
        } catch (Exception e) {
            logger.error("[History Error] Failed to send chat history: " + e.getMessage());
        }
    }

    // Send message to a specific user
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

    // Broadcast message to all users in a game
    private void broadcastToGame(String gameId, String message) {
        if (gameSessionsMap.containsKey(gameId)) {
            gameSessionsMap.get(gameId).forEach((username, session) -> {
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
}