package project.websocket;

import jakarta.websocket.OnClose;
import jakarta.websocket.OnError;
import jakarta.websocket.OnOpen;
import jakarta.websocket.Session;
import jakarta.websocket.server.PathParam;
import jakarta.websocket.server.ServerEndpoint;
import org.springframework.stereotype.Component;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.util.Collections;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.logging.Level;
import java.util.logging.Logger;

@ServerEndpoint("/game-updates/{gameId}")
@Component
public class GameStateServer {

    private static final Logger LOGGER = Logger.getLogger(GameStateServer.class.getName());
    private static final Map<Long, Set<Session>> gameSessions = new ConcurrentHashMap<>();
    private static final ObjectMapper objectMapper = new ObjectMapper();

    @OnOpen
    public void onOpen(Session session, @PathParam("gameId") String gameIdStr) {
        try {
            Long gameId = Long.parseLong(gameIdStr);
            gameSessions.computeIfAbsent(gameId, k -> Collections.synchronizedSet(Collections.newSetFromMap(new ConcurrentHashMap<>())))
                    .add(session);
            LOGGER.info("WebSocket connection opened for game updates [" + gameId + "]: " + session.getId());
        } catch (NumberFormatException e) {
            LOGGER.warning("Invalid gameId received in WebSocket path: " + gameIdStr);
            try { session.close(); } catch (IOException ioException) { /* ignore */ }
        }
    }

    @OnClose
    public void onClose(Session session, @PathParam("gameId") String gameIdStr) {
        try {
            Long gameId = Long.parseLong(gameIdStr);
            Set<Session> sessions = gameSessions.get(gameId);
            if (sessions != null) {
                sessions.remove(session);
                if (sessions.isEmpty()) {
                    gameSessions.remove(gameId);
                }
            }
            LOGGER.info("WebSocket connection closed for game updates [" + gameId + "]: " + session.getId());
        } catch (NumberFormatException e) {
            LOGGER.warning("Invalid gameId during WebSocket close: " + gameIdStr);
        }
    }

    @OnError
    public void onError(Session session, @PathParam("gameId") String gameIdStr, Throwable throwable) {
        LOGGER.log(Level.SEVERE, "WebSocket error for game updates [" + gameIdStr + "] on session " + session.getId(), throwable);
        try {
            Long gameId = Long.parseLong(gameIdStr);
            Set<Session> sessions = gameSessions.get(gameId);
            if (sessions != null) {
                sessions.remove(session);
                if (sessions.isEmpty()) {
                    gameSessions.remove(gameId);
                }
            }
        } catch (NumberFormatException e) {
            /* ignore */
        } finally {
            try { session.close(); } catch (IOException e) { /* ignore */ }
        }
    }

    public static void broadcastToGame(Long gameId, Object message) {
        Set<Session> sessions = gameSessions.get(gameId);
        if (sessions == null || sessions.isEmpty()) {
            LOGGER.fine("No active WebSocket sessions for game [" + gameId + "] to broadcast to.");
            return;
        }

        String jsonMessage;
        try {
            jsonMessage = objectMapper.writeValueAsString(message);
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Failed to serialize game state message to JSON for game [" + gameId + "]", e);
            return;
        }

        synchronized (sessions) {
            for (Session session : sessions) {
                if (session.isOpen()) {
                    try {
                        session.getBasicRemote().sendText(jsonMessage);
                    } catch (IOException e) {
                        LOGGER.log(Level.WARNING, "Failed to send game state update to session " + session.getId() + " for game [" + gameId + "]", e);
                    }
                }
            }
        }
        LOGGER.info("Broadcasted game update to game [" + gameId + "]: " + jsonMessage);
    }
}