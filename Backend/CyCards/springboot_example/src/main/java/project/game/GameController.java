package project.game;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import project.user.User;
import project.user.UserRepository;
import project.websocket.GameWebSocketService;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/games")
public class GameController {

    @Autowired
    private GameRepository gameRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private HandService handService;

    @Autowired
    private GameWebSocketService webSocketService;

    @PostMapping("/create")
    public ResponseEntity<Map<String, Object>> createGame() {
        User currentUser = getCurrentUser();
        if (currentUser == null) {
            return ResponseEntity.badRequest().body(Map.of("error", "Not authenticated"));
        }

        Game game = new Game(currentUser);
        gameRepository.save(game);

        Map<String, Object> response = new HashMap<>();
        response.put("gameId", game.getId());
        response.put("invitationCode", game.getInvitationCode());
        response.put("message", "Game created successfully");

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/join")
    public ResponseEntity<Map<String, Object>> joinGame(@RequestBody Map<String, String> joinRequest) {
        User currentUser = getCurrentUser();
        if (currentUser == null) {
            return ResponseEntity.badRequest().body(Map.of("error", "Not authenticated"));
        }

        String invitationCode = joinRequest.get("invitationCode");
        if (invitationCode == null) {
            return ResponseEntity.badRequest().body(Map.of("error", "Invitation code required"));
        }

        Optional<Game> gameOpt = gameRepository.findByInvitationCode(invitationCode);
        if (!gameOpt.isPresent()) {
            return ResponseEntity.badRequest().body(Map.of("error", "Invalid invitation code"));
        }

        Game game = gameOpt.get();
        if (!game.canJoin()) {
            return ResponseEntity.badRequest().body(Map.of("error", "Game is full or already started"));
        }

        if (game.getPlayers().stream().anyMatch(p -> p.getId().equals(currentUser.getId())) ||
                game.getCreator().getId().equals(currentUser.getId())) {
            return ResponseEntity.badRequest().body(Map.of("error", "You are already in this game"));
        }

        game.getPlayers().add(currentUser);
        gameRepository.save(game);

        webSocketService.sendSystemMessage(game.getId(), currentUser.getUsername() + " has joined the game.");

        Map<String, Object> response = new HashMap<>();
        response.put("gameId", game.getId());
        response.put("message", "Joined game successfully");
        return ResponseEntity.ok(response);
    }

    @PostMapping("/{gameId}/start")
    public ResponseEntity<Map<String, Object>> startGame(@PathVariable Long gameId) {
        User currentUser = getCurrentUser();
        if (currentUser == null) {
            return ResponseEntity.badRequest().body(Map.of("error", "Not authenticated"));
        }

        Optional<Game> gameOpt = gameRepository.findById(gameId);
        if (!gameOpt.isPresent()) {
            return ResponseEntity.notFound().build();
        }

        Game game = gameOpt.get();
        if (!game.isCreator(currentUser.getId())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("error", "Only the creator can start the game"));
        }

        if (!game.canStart()) {
            return ResponseEntity.badRequest().body(Map.of("error", "Game cannot be started yet"));
        }

        boolean started = game.startGame();
        if (started) {
            game = gameRepository.save(game);

            List<Long> playerIds = game.getPlayers().stream()
                    .map(User::getId)
                    .collect(Collectors.toList());
            handService.dealInitialHands(game.getId(), playerIds);

            webSocketService.sendGameStartedUpdate(game.getId(), game.getPlayers(), game.getCurrentPlayerId());
            webSocketService.sendSystemMessage(game.getId(), "Game started!");

            Map<String, Object> response = new HashMap<>();
            response.put("id", game.getId());
            response.put("message", "Game started successfully");
            return ResponseEntity.ok(response);
        } else {
            return ResponseEntity.badRequest().body(Map.of("error", "Could not start game"));
        }
    }

    @PostMapping("/{gameId}/leave")
    public ResponseEntity<Map<String, Object>> leaveGame(@PathVariable Long gameId) {
        User currentUser = getCurrentUser();
        if (currentUser == null) {
            return ResponseEntity.badRequest().body(Map.of("error", "Not authenticated"));
        }

        Optional<Game> gameOpt = gameRepository.findById(gameId);
        if (!gameOpt.isPresent()) {
            return ResponseEntity.notFound().build();
        }

        Game game = gameOpt.get();
        if (game.getCreator().getId().equals(currentUser.getId())) {
            gameRepository.delete(game);
            webSocketService.sendSystemMessage(game.getId(), "Game ended because the creator left.");
            return ResponseEntity.ok(Map.of("message", "Game deleted as creator left"));
        }

        if (game.getPlayers().removeIf(p -> p.getId().equals(currentUser.getId()))) {
            gameRepository.save(game);
            webSocketService.sendSystemMessage(game.getId(), currentUser.getUsername() + " has left the game.");
            return ResponseEntity.ok(Map.of("message", "Left game successfully"));
        }

        return ResponseEntity.badRequest().body(Map.of("error", "You are not in this game"));
    }

    @GetMapping("/lobby")
    public ResponseEntity<List<Map<String, Object>>> getLobby() {
        List<Game> waitingGames = gameRepository.findByStatus(Game.Status.WAITING);
        List<Map<String, Object>> lobby = waitingGames.stream().map(game -> {
            Map<String, Object> gameInfo = new HashMap<>();
            gameInfo.put("gameId", game.getId());
            gameInfo.put("invitationCode", game.getInvitationCode());
            gameInfo.put("creator", game.getCreator().getUsername());
            gameInfo.put("playerCount", game.getPlayers().size() + 1); // Include creator
            return gameInfo;
        }).collect(Collectors.toList());
        return ResponseEntity.ok(lobby);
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