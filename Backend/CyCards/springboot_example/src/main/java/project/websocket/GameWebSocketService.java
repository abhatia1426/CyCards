package project.websocket;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import project.game.Game;
import project.game.GameRepository;
import project.user.User;

import java.util.List;
import java.util.Optional;

@Service
public class GameWebSocketService {

    @Autowired
    private SimpMessagingTemplate messagingTemplate;

    @Autowired
    private GameRepository gameRepository;

    /**
     * Sends a system message to all players in a game.
     * @param gameId The ID of the game
     * @param message The system message content
     */
    public void sendSystemMessage(Long gameId, String message) {
        ChatMessage chatMessage = new ChatMessage("System", message, gameId);
        messagingTemplate.convertAndSend("/topic/game/" + gameId + "/chat", chatMessage);
    }

    /**
     * Sends a player chat message to all players in a game.
     * @param gameId The ID of the game
     * @param sender The username of the sender
     * @param content The message content
     */
    public void sendChatMessage(Long gameId, String sender, String content) {
        ChatMessage chatMessage = new ChatMessage(sender, content, gameId);
        messagingTemplate.convertAndSend("/topic/game/" + gameId + "/chat", chatMessage);
    }

    /**
     * Sends a game state update when the game starts.
     * @param gameId The ID of the game
     * @param players List of players in the game
     * @param currentPlayerId ID of the current player
     */
    public void sendGameStartedUpdate(Long gameId, List<User> players, Long currentPlayerId) {
        GameStateMessage state = new GameStateMessage(
                gameId,
                "IN_PROGRESS",
                players.stream().map(User::getUsername).toList(),
                currentPlayerId
        );
        messagingTemplate.convertAndSend("/topic/game/" + gameId + "/state", state);
    }

    /**
     * Sends a game state update for any game event (e.g., card played, turn change).
     * @param game The game object
     */
    public void sendGameStateUpdate(Game game) {
        GameStateMessage state = new GameStateMessage(
                game.getId(),
                game.getStatus().toString(),
                game.getPlayers().stream().map(User::getUsername).toList(),
                game.getCurrentPlayerId()
        );
        messagingTemplate.convertAndSend("/topic/game/" + game.getId() + "/state", state);
    }

    /**
     * Gets the current state of a game.
     * @param gameId The ID of the game
     * @return GameStateMessage containing current game state
     */
    public GameStateMessage getGameState(Long gameId) {
        Optional<Game> gameOpt = gameRepository.findById(gameId);
        if (gameOpt.isPresent()) {
            Game game = gameOpt.get();
            return new GameStateMessage(
                    game.getId(),
                    game.getStatus().toString(),
                    game.getPlayers().stream().map(User::getUsername).toList(),
                    game.getCurrentPlayerId()
            );
        }
        return null;
    }
}