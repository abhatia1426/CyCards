package project.game;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import project.card.Card;
import project.user.User;
import project.user.UserRepository;
import project.websocket.GameWebSocketService;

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
    private GameRepository gameRepository;

    @Autowired
    private GameWebSocketService webSocketService;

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
    public ResponseEntity<Map<String, Object>> playCard(
            @PathVariable Long gameId,
            @PathVariable Long cardId,
            @RequestParam(required = false) String chosenColor) {

        User currentUser = getCurrentUser();
        if (currentUser == null) {
            return ResponseEntity.badRequest().body(Map.of("message", "Not authenticated"));
        }

        try {
            Card card = handService.playCard(currentUser.getId(), cardId, gameId, chosenColor);
            Optional<Game> gameOpt = gameRepository.findById(gameId);
            if (gameOpt.isPresent()) {
                Game game = gameOpt.get();
                webSocketService.sendGameStateUpdate(game);
                webSocketService.sendSystemMessage(gameId, currentUser.getUsername() + " played a card.");
            }
            return ResponseEntity.ok(Map.of("message", "Card played successfully", "card", card));
        } catch (IllegalStateException e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }

    @PostMapping("/game/{gameId}/draw-card")
    public ResponseEntity<Map<String, Object>> drawCard(@PathVariable Long gameId) {
        User currentUser = getCurrentUser();
        if (currentUser == null) {
            return ResponseEntity.badRequest().body(Map.of("message", "Not authenticated"));
        }

        try {
            Card drawnCard = handService.drawCardForPlayer(currentUser.getId(), gameId);
            return ResponseEntity.ok(Map.of(
                    "message", "Card drawn successfully",
                    "card", drawnCard
            ));
        } catch (IllegalStateException e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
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
            return ResponseEntity.ok(Map.of("message", "UNO called successfully"));
        } catch (IllegalStateException e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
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
            return ResponseEntity.ok(result);
        } catch (IllegalStateException e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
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