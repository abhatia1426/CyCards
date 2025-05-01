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
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.Hashtable;
import java.util.Map;

/**
 * LobbyServer handles a lobby where up to 4 players can connect
 * before starting a game.
 */
@ServerEndpoint("/lobby/{username}")
@Component
public class LobbyServer {

    private static Map<Session, String> sessionUsernameMap = new Hashtable<>();
    private static Map<String, Session> usernameSessionMap = new Hashtable<>();

    private static final int MAX_PLAYERS = 4;
    private final Logger logger = LoggerFactory.getLogger(LobbyServer.class);

    @OnOpen
    public void onOpen(Session session, @PathParam("username") String username) throws IOException {
        logger.info("[Lobby onOpen] " + username);

        if (usernameSessionMap.size() >= MAX_PLAYERS) {
            logger.info("[Lobby full] Rejecting new connection: " + username);
            session.getBasicRemote().sendText("Lobby full. Cannot join.");
            session.close();
            return;
        }

        if (usernameSessionMap.containsKey(username)) {
            session.getBasicRemote().sendText("Username already exists");
            session.close();
            return;
        }

        sessionUsernameMap.put(session, username);
        usernameSessionMap.put(username, session);

        broadcastPlayerList();
    }


    @OnMessage
    public void onMessage(Session session, String message) throws IOException {
        String username = sessionUsernameMap.get(session);
        logger.info("[Lobby onMessage] " + username + ": " + message);

        if ("START_GAME".equals(message)) {
            logger.info("[Lobby] Start game triggered by " + username);
            broadcast("START_GAME");
        } else if ("LEAVE_LOBBY".equals(message)) {
            logger.info("[Lobby] " + username + " is leaving the lobby manually");
            sessionUsernameMap.remove(session);
            usernameSessionMap.remove(username);
            broadcastPlayerList();
        }
    }


//    @OnMessage
//    public void onMessage(Session session, String message) throws IOException {
//        String username = sessionUsernameMap.get(session);
//        logger.info("[Lobby onMessage] " + username + ": " + message);
//
//        if ("START_GAME".equals(message)) {
//            logger.info("[Lobby] Start game triggered by " + username);
//            broadcast("START_GAME");
//        }
//        // (Optionally: handle other messages here)
//    }


    @OnClose
    public void onClose(Session session) throws IOException {
        String username = sessionUsernameMap.get(session);
        logger.info("[Lobby onClose] " + username);

        sessionUsernameMap.remove(session);
        usernameSessionMap.remove(username);

        broadcastPlayerList();
    }

    @OnError
    public void onError(Session session, Throwable throwable) {
        logger.info("[Lobby onError] " + throwable.getMessage());
    }

    private void broadcastPlayerList() {
        try {
            StringBuilder playerList = new StringBuilder();
            for (String username : usernameSessionMap.keySet()) {
                playerList.append(username).append(",");
            }

            if (playerList.length() > 0) {
                playerList.setLength(playerList.length() - 1); // Remove trailing comma
            }

            String message = "LOBBY_PLAYERS:" + playerList.toString();
            for (Session session : sessionUsernameMap.keySet()) {
                session.getBasicRemote().sendText(message);
            }

            logger.info("[Lobby broadcast] " + message);

        } catch (IOException e) {
            logger.error("[Lobby broadcast error] " + e.getMessage());
        }
    }

    private void broadcast(String message) {
        sessionUsernameMap.forEach((session, username) -> {
            try {
                session.getBasicRemote().sendText(message);
            } catch (IOException e) {
                logger.error("[Broadcast Exception] " + e.getMessage());
            }
        });
    }

}
