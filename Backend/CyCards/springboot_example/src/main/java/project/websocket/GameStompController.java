package project.websocket;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.MessageExceptionHandler;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.messaging.simp.annotation.SendToUser;
import org.springframework.stereotype.Controller;
import project.Game.Game;
import project.Game.GameService;
import project.Game.dto.DrawCardRequestDto;
import project.Game.dto.JoinGameRequestDto;
import project.Game.dto.LobbyUpdateDto;
import project.Game.dto.PlayCardRequestDto;
import project.Game.dto.StartGameRequestDto;
import project.user.User;
import project.user.UserRepository;

import java.security.Principal;

@Controller
public class GameStompController {

    private static final Logger logger = LoggerFactory.getLogger(GameStompController.class);

    private final GameService gameService;
    private final UserRepository userRepository;
    private final SimpMessagingTemplate messagingTemplate;

    @Autowired
    public GameStompController(GameService gameService,
                               UserRepository userRepository,
                               SimpMessagingTemplate messagingTemplate) {
        this.gameService = gameService;
        this.userRepository = userRepository;
        this.messagingTemplate = messagingTemplate;
    }

    @MessageMapping("/game/join")
    public void handleJoinGame(@Payload JoinGameRequestDto joinRequest, Principal principal) {
        if (principal == null) {
            logger.error("Attempt to join game without authenticated principal.");
            return;
        }
        String username = principal.getName();
        User joiningUser = userRepository.findByUsername(username);
        if (joiningUser == null) {
            logger.error("User {} not found in repository, though principal exists.", username);
            messagingTemplate.convertAndSendToUser(username, "/queue/errors", "Error joining game: User not found.");
            return;
        }
        logger.info("User {} attempting to join game with code: {}", username, joinRequest.getInvitationCode());
        try {
            Game joinedGame = gameService.joinGame(joinRequest.getInvitationCode(), joiningUser);
            messagingTemplate.convertAndSendToUser(
                    username,
                    "/queue/join-status",
                    new LobbyUpdateDto(joinedGame, "Successfully joined lobby for game: " + joinedGame.getInvitationCode())
            );
            logger.info("User {} successfully joined game {}", username, joinedGame.getInvitationCode());
        } catch (Exception e) {
            logger.error("Error during join game attempt by user {}: {}", username, e.getMessage());
            messagingTemplate.convertAndSendToUser(username, "/queue/errors", "Error joining game: " + e.getMessage());
        }
    }

    @MessageMapping("/game/start")
    public void handleStartGame(@Payload StartGameRequestDto startRequest, Principal principal) {
        if (principal == null) {
            logger.error("Attempt to start game without authenticated principal.");
            return;
        }
        String username = principal.getName();
        User startingUser = userRepository.findByUsername(username);

        if (startingUser == null) {
            logger.error("User {} not found for starting game.", username);
            messagingTemplate.convertAndSendToUser(username, "/queue/errors", "Error starting game: User not found.");
            return;
        }
        logger.info("User {} attempting to start game with code: {}", username, startRequest.getInvitationCode());
        try {
            gameService.startGame(startRequest.getInvitationCode(), startingUser);
        } catch (Exception e) {
            logger.error("Error during start game attempt by user {}: {}", username, e.getMessage());
            messagingTemplate.convertAndSendToUser(
                    username,
                    "/queue/errors",
                    "Error starting game: " + e.getMessage()
            );
        }
    }

    @MessageMapping("/game/playCard")
    public void handlePlayCard(@Payload PlayCardRequestDto playRequest, Principal principal) {
        if (principal == null) {
            logger.error("Attempt to play card without authenticated principal.");
            return;
        }
        String username = principal.getName();
        User player = userRepository.findByUsername(username);

        if (player == null) {
            logger.error("User {} not found for playing card.", username);
            messagingTemplate.convertAndSendToUser(username, "/queue/errors", "Error playing card: User not found.");
            return;
        }

        logger.info("User {} attempting to play cardId: {} in game: {} (chosen color: {})",
                username, playRequest.getCardId(), playRequest.getInvitationCode(), playRequest.getChosenColor());

        try {
            gameService.playCard(
                    playRequest.getInvitationCode(),
                    player,
                    playRequest.getCardId(),
                    playRequest.getChosenColor()
            );
        } catch (Exception e) {
            logger.error("Error during play card attempt by user {}: {}", username, e.getMessage());
            messagingTemplate.convertAndSendToUser(
                    username,
                    "/queue/errors",
                    "Error playing card: " + e.getMessage()
            );
        }
    }

    @MessageMapping("/game/drawCard")
    public void handleDrawCard(@Payload DrawCardRequestDto drawRequest, Principal principal) {
        if (principal == null) {
            logger.error("Attempt to draw card without authenticated principal.");
            return;
        }
        String username = principal.getName();
        User player = userRepository.findByUsername(username);

        if (player == null) {
            logger.error("User {} not found for drawing card.", username);
            messagingTemplate.convertAndSendToUser(username, "/queue/errors", "Error drawing card: User not found.");
            return;
        }

        logger.info("User {} attempting to draw a card in game: {}", username, drawRequest.getInvitationCode());

        try {
            gameService.drawCard(drawRequest.getInvitationCode(), player);
        } catch (Exception e) {
            logger.error("Error during draw card attempt by user {}: {}", username, e.getMessage());
            messagingTemplate.convertAndSendToUser(
                    username,
                    "/queue/errors",
                    "Error drawing card: " + e.getMessage()
            );
        }
    }

    @MessageExceptionHandler
    @SendToUser("/queue/errors")
    public String handleException(Throwable exception, Principal principal) {
        String userDisplay = principal != null ? principal.getName() : "unknown user";
        logger.error("Exception in STOMP controller for {}: {}", userDisplay, exception.getMessage(), exception);
        return "Server error: " + exception.getMessage();
    }
}