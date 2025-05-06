package project.Game;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import project.Game.dto.GameCreationResponseDto;
import project.user.User;
import project.user.UserRepository;

import java.security.Principal; // Can also use this directly as a method parameter

@RestController
@RequestMapping("/api/games") // Base path for game-related HTTP endpoints
public class GameController {

    private static final Logger logger = LoggerFactory.getLogger(GameController.class);

    private final GameService gameService;
    private final UserRepository userRepository;

    @Autowired
    public GameController(GameService gameService, UserRepository userRepository) {
        this.gameService = gameService;
        this.userRepository = userRepository;
    }

    @PostMapping("/create")
    public ResponseEntity<?> createGame(Principal principal) { // Spring Security will inject the Principal
        if (principal == null || principal.getName() == null) {
            logger.warn("Attempt to create game without authentication.");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("User must be authenticated to create a game.");
        }

        String username = principal.getName();
        User creator = userRepository.findByUsername(username);

        if (creator == null) {
            logger.error("Authenticated user '{}' not found in the database.", username);
            // This case should ideally not happen if authentication is working correctly
            // and the user exists in your User table.
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Authenticated user details could not be retrieved.");
        }

        try {
            logger.info("User {} attempting to create a new game.", username);
            Game newGame = gameService.createGame(creator);
            GameCreationResponseDto responseDto = new GameCreationResponseDto(newGame);
            logger.info("Game created successfully with ID: {} and code: {}", newGame.getId(), newGame.getInvitationCode());
            return ResponseEntity.status(HttpStatus.CREATED).body(responseDto);
        } catch (IllegalArgumentException e) {
            logger.error("Illegal argument while creating game for user {}: {}", username, e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        } catch (IllegalStateException e) {
            logger.error("Illegal state while creating game for user {}: {}", username, e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
        } catch (Exception e) {
            logger.error("Unexpected error while creating game for user {}: {}", username, e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("An unexpected error occurred while creating the game.");
        }
    }

    // We will add other HTTP endpoints here later if needed, e.g.,
    // GET /api/games/waiting (to list joinable lobbies)
    // GET /api/games/{gameId}/status
}