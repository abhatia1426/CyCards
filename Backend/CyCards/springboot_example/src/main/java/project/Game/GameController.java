package project.Game;

//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.http.HttpStatus;
//import org.springframework.http.ResponseEntity;
//import org.springframework.security.core.Authentication;
//import org.springframework.security.core.context.SecurityContextHolder;
//import org.springframework.web.bind.annotation.*;
//import project.user.User;
//import project.user.UserRepository;
//import project.websocket.LobbyUpdateServer;
//import project.websocket.LobbyUpdateMessage;
//import project.websocket.GameStateServer;
//import project.websocket.GameStateMessage;
//import project.game.HandService;
//
//import java.util.HashMap;
//import java.util.List;
//import java.util.Map;
//import java.util.Optional;
//import java.util.Random;
//import java.util.stream.Collectors;
//import java.util.logging.Logger;

//@RestController
//@RequestMapping("/api/games")
public class GameController {
}

//    private static final Logger LOGGER = Logger.getLogger(GameController.class.getName());
//    private static final int MAX_PLAYERS = 4;
//
//    @Autowired
//    private GameRepository gameRepository;
//
//    @Autowired
//    private UserRepository userRepository;
//
//    @Autowired
//    private HandService handService;
//
//    @PostMapping("/create")
//    public ResponseEntity<Map<String, Object>> createGame() {
//        User currentUser = getCurrentUser();
//        if (currentUser == null) {
//            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", "Not authenticated"));
//        }
//        String uniqueCode;
//        Random random = new Random();
//        int attempts = 0;
//        do {
//            uniqueCode = String.format("%06d", random.nextInt(1000000));
//            attempts++;
//            if (attempts > 100) {
//                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of("error", "Could not generate unique invitation code"));
//            }
//        } while (gameRepository.existsByInvitationCode(uniqueCode));
//
//        Game game = new Game(currentUser, uniqueCode);
//        game = gameRepository.save(game);
//
//        LobbyUpdateServer.broadcast(new LobbyUpdateMessage("LOBBY_CREATED", game));
//
//        Map<String, Object> response = new HashMap<>();
//        response.put("gameId", game.getId());
//        response.put("invitationCode", game.getInvitationCode());
//        response.put("players", game.getPlayers().stream().map(User::getUsername).collect(Collectors.toList()));
//        response.put("message", "Game lobby created successfully");
//
//        return ResponseEntity.status(HttpStatus.CREATED).body(response);
//    }
//
//    @PostMapping("/join")
//    public ResponseEntity<Map<String, Object>> joinGame(@RequestBody Map<String, String> joinRequest) {
//        User currentUser = getCurrentUser();
//        if (currentUser == null) {
//            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", "Not authenticated"));
//        }
//        String invitationCode = joinRequest.get("invitationCode");
//        if (invitationCode == null || invitationCode.trim().isEmpty()) {
//            return ResponseEntity.badRequest().body(Map.of("error", "Invitation code required"));
//        }
//        Optional<Game> gameOpt = gameRepository.findByInvitationCode(invitationCode);
//        if (!gameOpt.isPresent()) {
//            return ResponseEntity.badRequest().body(Map.of("error", "Invalid invitation code"));
//        }
//        Game game = gameOpt.get();
//        if (game.getStatus() != Game.Status.WAITING) {
//            return ResponseEntity.badRequest().body(Map.of("error", "Game is not waiting for players"));
//        }
//        if (game.hasPlayer(currentUser.getId())) {
//            return ResponseEntity.badRequest().body(Map.of("error", "You are already in this game"));
//        }
//        if (game.getPlayers().size() >= MAX_PLAYERS) {
//            return ResponseEntity.badRequest().body(Map.of("error", "Game lobby is full"));
//        }
//        game.getPlayers().add(currentUser);
//        game = gameRepository.save(game);
//
//        LobbyUpdateServer.broadcast(new LobbyUpdateMessage("LOBBY_PLAYER_JOINED", game));
//        GameStateServer.broadcastToGame(game.getId(), new GameStateMessage(game));
//
//        Map<String, Object> response = new HashMap<>();
//        response.put("gameId", game.getId());
//        response.put("players", game.getPlayers().stream().map(User::getUsername).collect(Collectors.toList()));
//        response.put("message", "Joined game successfully");
//        return ResponseEntity.ok(response);
//    }
//
//    @PostMapping("/{gameId}/start")
//    public ResponseEntity<Map<String, Object>> startGame(@PathVariable Long gameId) {
//        User currentUser = getCurrentUser();
//        if (currentUser == null) {
//            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", "Not authenticated"));
//        }
//        Optional<Game> gameOpt = gameRepository.findById(gameId);
//        if (!gameOpt.isPresent()) {
//            return ResponseEntity.notFound().build();
//        }
//        Game game = gameOpt.get();
//        if (!game.isCreator(currentUser.getId())) {
//            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("error", "Only the lobby creator can start the game"));
//        }
//        if (game.getStatus() != Game.Status.WAITING) {
//            return ResponseEntity.badRequest().body(Map.of("error", "Game is not waiting to be started"));
//        }
//        if (game.getPlayers().size() != MAX_PLAYERS) {
//            return ResponseEntity.badRequest().body(Map.of("error", "Game requires exactly " + MAX_PLAYERS + " players to start"));
//        }
//
//        boolean started = game.startGame();
//
//        if (started) {
//            List<Long> playerIds = game.getPlayers().stream().map(User::getId).collect(Collectors.toList());
//            handService.dealInitialHands(game.getId(), playerIds);
//            LOGGER.info("Dealt initial hands for game " + game.getId());
//
//            game = gameRepository.save(game);
//
//            LobbyUpdateServer.broadcast(new LobbyUpdateMessage("LOBBY_STARTED", game));
//            GameStateServer.broadcastToGame(game.getId(), new GameStateMessage(game));
//
//            Map<String, Object> response = new HashMap<>();
//            response.put("gameId", game.getId());
//            response.put("status", game.getStatus().toString());
//            response.put("currentPlayerId", game.getCurrentPlayerId());
//            response.put("players", game.getPlayers().stream().map(User::getUsername).collect(Collectors.toList()));
//            response.put("message", "Game started successfully");
//            return ResponseEntity.ok(response);
//        } else {
//            return ResponseEntity.badRequest().body(Map.of("error", "Could not start game due to an internal issue"));
//        }
//    }
//
//    private User getCurrentUser() {
//        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
//        if (auth == null || !auth.isAuthenticated() || "anonymousUser".equals(auth.getPrincipal())) {
//            return null;
//        }
//        String username = auth.getName();
//        return userRepository.findByUsername(username).orElse(null);
//    }
//}