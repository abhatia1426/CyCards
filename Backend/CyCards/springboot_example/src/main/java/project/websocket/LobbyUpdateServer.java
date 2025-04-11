package project.websocket;

import jakarta.websocket.OnClose;
import jakarta.websocket.OnError;
import jakarta.websocket.OnOpen;
import jakarta.websocket.Session;
import jakarta.websocket.server.ServerEndpoint;
import org.springframework.stereotype.Component;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;
import java.util.logging.Level;
import java.util.logging.Logger;

@ServerEndpoint("/lobby-updates")
@Component
public class LobbyUpdateServer {

    private static final Logger LOGGER = Logger.getLogger(LobbyUpdateServer.class.getName());
    private static final Set<Session> sessions = Collections.synchronizedSet(new HashSet<>());
    private static final ObjectMapper objectMapper = new ObjectMapper();

    @OnOpen
    public void onOpen(Session session) {
        sessions.add(session);
        LOGGER.info("WebSocket connection opened for lobby updates: " + session.getId());
    }

    @OnClose
    public void onClose(Session session) {
        sessions.remove(session);
        LOGGER.info("WebSocket connection closed for lobby updates: " + session.getId());
    }

    @OnError
    public void onError(Session session, Throwable throwable) {
        LOGGER.log(Level.SEVERE, "WebSocket error for lobby updates on session " + session.getId(), throwable);
        sessions.remove(session);
        try {
            session.close();
        } catch (IOException e) {
            LOGGER.log(Level.SEVERE, "Failed to close session " + session.getId() + " after error", e);
        }
    }

    public static void broadcast(LobbyUpdateMessage message) {
        String jsonMessage;
        try {
            jsonMessage = objectMapper.writeValueAsString(message);
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Failed to serialize LobbyUpdateMessage to JSON", e);
            return;
        }

        synchronized (sessions) {
            for (Session session : sessions) {
                if (session.isOpen()) {
                    try {
                        session.getBasicRemote().sendText(jsonMessage);
                        LOGGER.fine("Sent lobby update to session " + session.getId() + ": " + jsonMessage);
                    } catch (IOException e) {
                        LOGGER.log(Level.WARNING, "Failed to send lobby update to session " + session.getId(), e);
                    }
                }
            }
        }
        LOGGER.info("Broadcasted lobby update: " + jsonMessage);
    }
}