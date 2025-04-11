package project.game;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import project.card.Card;
import project.user.User;
import project.user.UserRepository;
import project.websocket.GameStateServer; // Import GameStateServer
import project.websocket.GameStateMessage; // Import GameStateMessage

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/hands")
public class HandController {

    @Autowired
    private PlayerCardRepository playerCardRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private HandService handService;

    @Autowired
    private GameRepository gameRepository; // Inject GameRepository

    @GetMapping("/game/{gameId}/my-cards")
    public ResponseEntity<?> getMyHand(@PathVariable Long gameId) {
        User currentUser = getCurrentUser();
        if (currentUser == null) {
            return ResponseEntity.badRequest().body(Map.of("message", "Not authenticated"));
        }
        List<PlayerCard> cards = playerCardRepository.findByUserIdAndGameId(currentUser.getId(), gameId);
        return ResponseEntity.ok(cards);
    }

    @GetMapping("/game/{gameId}/player/{playerId}")
    public ResponseEntity<?> getPlayerHand(@PathVariable Long gameId, @PathVariable Long playerId) {
        User currentUser = getCurrentUser();
        if (currentUser == null || (!currentUser.hasRole(User.Role.ADMIN) && !currentUser.getId().equals(playerId))) {
            return ResponseEntity.status(403).body(Map.of("message", "Unauthorized"));
        }
        List<PlayerCard> cards = playerCardRepository.findByUserIdAndGameId(playerId, gameId);
        return ResponseEntity.ok(cards);
    }

    @GetMapping("/game/{gameId}/counts")
    public ResponseEntity<?> getCardCounts(@PathVariable Long gameId) {
        List<User> players = playerCardRepository.findDistinctUsersByGameId(gameId);
        Map<Long, Integer> cardCounts = new HashMap<>();
        for (User player : players) {
            int count = playerCardRepository.countCardsByUserIdAndGameId(player.getId(), gameId);
            cardCounts.put(player.getId(), count);
        }
        return ResponseEntity.ok(cardCounts);
    }

    @PostMapping("/game/{gameId}/play-card/{cardId}")
    public ResponseEntity<Object> playCard(
            @PathVariable Long gameId,
            @PathVariable Long cardId,
            @RequestParam(required = false) String chosenColor) {

        User currentUser = getCurrentUser();
        if (currentUser == null) {
            return ResponseEntity.badRequest().body(Map.of("message", "Not authenticated"));
        }

        try {
            Card playedCard = handService.playCard(currentUser.getId(), cardId, gameId, chosenColor);

            Game updatedGame = gameRepository.findById(gameId)
                    .orElseThrow(() -> new IllegalStateException("Game not found after playing card"));

            GameStateServer.broadcastToGame(gameId, new GameStateMessage(updatedGame));

            return ResponseEntity.ok(Map.of("message", "Card played successfully", "card", playedCard));
        } catch (IllegalStateException e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(Map.of("message", "An unexpected error occurred."));
        }
    }

    @PostMapping("/game/{gameId}/draw-card")
    public ResponseEntity<Object> drawCard(@PathVariable Long gameId) {
        User currentUser = getCurrentUser();
        if (currentUser == null) {
            return ResponseEntity.badRequest().body(Map.of("message", "Not authenticated"));
        }

        try {
            Card drawnCard = handService.drawCardForPlayer(currentUser.getId(), gameId);

            Game updatedGame = gameRepository.findById(gameId)
                    .orElseThrow(() -> new IllegalStateException("Game not found after drawing card"));

            GameStateServer.broadcastToGame(gameId, new GameStateMessage(updatedGame));


            return ResponseEntity.ok(Map.of("message", "Card drawn successfully", "card", drawnCard));
        } catch (IllegalStateException e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(Map.of("message", "An unexpected error occurred."));
        }
    }

    @PostMapping("/game/{gameId}/call-uno")
    public ResponseEntity<Map<String, Object>> callUno(@PathVariable Long gameId) {
        User currentUser = getCurrentUser();
        if (currentUser == null) {
            return ResponseEntity.badRequest().body(Map.of("message", "Not authenticated"));
        }

        try {
            handService.callUno(gameId, currentUser.getId());

            Game updatedGame = gameRepository.findById(gameId)
                    .orElseThrow(() -> new IllegalStateException("Game not found after calling uno"));

            GameStateServer.broadcastToGame(gameId, new GameStateMessage(updatedGame));

            return ResponseEntity.ok(Map.of("message", "UNO called successfully"));
        } catch (IllegalStateException e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(Map.of("message", "An unexpected error occurred."));
        }
    }

    @PostMapping("/game/{gameId}/call-out/{targetPlayerId}")
    public ResponseEntity<Map<String, Object>> callOutPlayer(
            @PathVariable Long gameId,
            @PathVariable Long targetPlayerId) {

        User currentUser = getCurrentUser();
        if (currentUser == null) {
            return ResponseEntity.badRequest().body(Map.of("message", "Not authenticated"));
        }

        try {
            Map<String, Object> result = handService.callOutPlayer(gameId, currentUser.getId(), targetPlayerId);

            Game updatedGame = gameRepository.findById(gameId)
                    .orElseThrow(() -> new IllegalStateException("Game not found after calling out player"));

            GameStateServer.broadcastToGame(gameId, new GameStateMessage(updatedGame));

            return ResponseEntity.ok(result);
        } catch (IllegalStateException e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(Map.of("message", "An unexpected error occurred."));
        }
    }

    private User getCurrentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || "anonymousUser".equals(auth.getPrincipal())) {
            return null;
        }
        String username = auth.getName();
        return userRepository.findByUsername(username).orElse(null);
    }
}