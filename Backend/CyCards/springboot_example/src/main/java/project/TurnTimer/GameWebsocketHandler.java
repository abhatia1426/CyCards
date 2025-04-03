package project.TurnTimer;

import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class GameWebsocketHandler extends TextWebSocketHandler {

    private final List<WebSocketSession> sessions = new ArrayList<>();
    private int currentPlayerIndex = 0;
    private final String[] players = {"Player1", "Player2", "Player3", "Player4"};
    private String currentCard = "YELLOW_8"; // Example initial card
    private Long turnStartTime = null; // Track when the current turn started
    private final Map<String, List<Long>> turnDurations = new HashMap<>(); // Store turn durations per player

    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws Exception {
        sessions.add(session);
        System.out.println("New connection: " + session.getId());
        sendGameState(session); // Send initial game state to new client

        // Initialize turn durations map for each player
        for (String player : players) {
            turnDurations.putIfAbsent(player, new ArrayList<>());
        }
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) throws Exception {
        sessions.remove(session);
        System.out.println("Connection closed: " + session.getId());
    }

    @Override
    public void handleTextMessage(WebSocketSession session, TextMessage message) throws Exception {
        String payload = message.getPayload();
        System.out.println("Received: " + payload);

        switch (payload) {
            case "START_TURN":
                // Record the start time of the turn
                turnStartTime = System.currentTimeMillis();
                broadcastGameState();
                break;
            case "PLAY_CARD":
                // End of turn, calculate duration and move to next player
                recordTurnDuration();
                nextPlayer();
                broadcastGameState();
                break;
            case "DRAW_CARD":
                // End of turn, calculate duration and move to next player
                recordTurnDuration();
                nextPlayer();
                broadcastGameState();
                break;
            case "UNO":
                // Handle UNO callout (no turn end here)
                broadcastMessage("Player " + players[currentPlayerIndex] + " called UNO!");
                break;
            case "TIMER_EXPIRED":
                // End of turn due to timeout, calculate duration and move to next player
                recordTurnDuration();
                nextPlayer();
                broadcastGameState();
                break;
            case "GET_AVERAGE_TURN_TIME":
                // Send average turn time for all players
                sendAverageTurnTimes(session);
                break;
            default:
                System.out.println("Unknown message: " + payload);
        }
    }

    private void nextPlayer() {
        currentPlayerIndex = (currentPlayerIndex + 1) % players.length;
        turnStartTime = null; // Reset for the next turn
    }

    private void recordTurnDuration() {
        if (turnStartTime != null) {
            long turnEndTime = System.currentTimeMillis();
            long duration = turnEndTime - turnStartTime; // Duration in milliseconds
            String currentPlayer = players[currentPlayerIndex];
            turnDurations.get(currentPlayer).add(duration);
            System.out.println(currentPlayer + " turn duration: " + duration + "ms");
        }
    }

    private void broadcastGameState() throws IOException {
        String gameState = String.format(
                "{\"currentPlayer\": \"%s\", \"currentCard\": \"%s\"}",
                players[currentPlayerIndex], currentCard
        );
        broadcastMessage(gameState);
    }

    private void sendGameState(WebSocketSession session) throws IOException {
        String gameState = String.format(
                "{\"currentPlayer\": \"%s\", \"currentCard\": \"%s\"}",
                players[currentPlayerIndex], currentCard
        );
        session.sendMessage(new TextMessage(gameState));
    }

    private void broadcastMessage(String message) throws IOException {
        for (WebSocketSession session : sessions) {
            if (session.isOpen()) {
                session.sendMessage(new TextMessage(message));
            }
        }
    }

    // New method to calculate and send average turn times
    private void sendAverageTurnTimes(WebSocketSession session) throws IOException {
        StringBuilder response = new StringBuilder("{\"averageTurnTimes\": {");
        boolean first = true;

        for (String player : players) {
            List<Long> durations = turnDurations.get(player);
            double average = durations.isEmpty() ? 0 : durations.stream().mapToLong(Long::longValue).average().getAsDouble() / 1000.0; // Convert to seconds

            if (!first) {
                response.append(",");
            }
            response.append(String.format("\"%s\": %.2f", player, average));
            first = false;
        }
        response.append("}}");

        session.sendMessage(new TextMessage(response.toString()));
        System.out.println("Sent average turn times: " + response);
    }
}