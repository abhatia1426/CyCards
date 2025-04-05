package project.websocket;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import project.game.Game;
import project.game.GameRepository;
import project.user.User;
import project.user.UserRepository;

import java.util.Optional;

@Controller
public class WebSocketController {

    @Autowired
    private GameWebSocketService webSocketService;

    @Autowired
    private SimpMessagingTemplate messagingTemplate;

    @Autowired
    private GameRepository gameRepository;

    @Autowired
    private UserRepository userRepository;

    @MessageMapping("/game/{gameId}/chat")
    @SendTo("/topic/game/{gameId}/chat")
    public ChatMessage handleChatMessage(
            @DestinationVariable Long gameId,
            @Payload ChatMessage message) {

        // Set the current timestamp
        message.setTimestamp(System.currentTimeMillis());

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || "anonymousUser".equals(auth.getPrincipal())) {
            // Return null to prevent message from being broadcast if user not authenticated
            return null;
        }

        String sender = auth.getName();
        Optional<Game> gameOpt = gameRepository.findById(gameId);
        Optional<User> userOpt = userRepository.findByUsername(sender);

        if (gameOpt.isPresent() && userOpt.isPresent() && gameOpt.get().hasPlayer(userOpt.get().getId())) {
            // Set the authenticated sender's name
            message.setSender(sender);
            return message;
        }

        return null;
    }

    @MessageMapping("/game/{gameId}/update")
    public void updateGameState(@DestinationVariable Long gameId) {
        Optional<Game> gameOpt = gameRepository.findById(gameId);
        if (gameOpt.isPresent()) {
            webSocketService.sendGameStateUpdate(gameOpt.get());
        }
    }

    /**
     * Public method that can be called from other controllers to notify
     * about game events
     */
    public void notifyGameStateChanged(Game game) {
        webSocketService.sendGameStateUpdate(game);
    }

    /**
     * Public method that can be called from other controllers to send
     * system messages
     */
    public void sendSystemMessage(Long gameId, String message) {
        webSocketService.sendSystemMessage(gameId, message);
    }
}