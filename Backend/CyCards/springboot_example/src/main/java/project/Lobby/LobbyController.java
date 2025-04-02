package project.Lobby;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import project.Game.GameService;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Logger;

@RestController
@RequestMapping("/api/lobbies")
public class LobbyController {

    private static final Logger LOGGER = Logger.getLogger(LobbyController.class.getName());

    @Autowired
    private LobbyService lobbyService;

    @Autowired
    private GameService gameService;

    //GET all active lobbies
    @GetMapping
    public ResponseEntity<?> getAllLobbies() {
        LOGGER.info("Fetching all active lobbies");
        List<Lobby> lobbies = lobbyService.getActiveLobbies();
        LOGGER.info("Found " + lobbies.size() + " active lobbies");
        return ResponseEntity.ok(lobbies);
    }

    //GET a lobby by ID, including players
    @GetMapping("/{lobbyId}")
    public ResponseEntity<?> getLobbyById(@PathVariable Long lobbyId) {
        LOGGER.info("Fetching lobby with ID: " + lobbyId);

        Lobby lobby = lobbyService.findLobbyByCode(lobbyId.toString());
        if (lobby == null) {
            LOGGER.warning("Lobby with ID " + lobbyId + " not found");
            return ResponseEntity.badRequest().body(Map.of(
                    "message", "Lobby not found"
            ));
        }

        //Get players in the lobby
        List<String> players = lobbyService.getPlayersInLobby(lobby.getId());

        //Return lobby details with players
        Map<String, Object> response = new HashMap<>();
        response.put("lobby", lobby);
        response.put("players", players);

        LOGGER.info("Found lobby with " + players.size() + " players");
        return ResponseEntity.ok(response);
    }

    //POST to create a new lobby
    @PostMapping
    public ResponseEntity<?> createLobby(@RequestBody Map<String, Object> request) {
        LOGGER.info("Received request to create a new lobby");

        if (!request.containsKey("creatorId")) {
            LOGGER.warning("Invalid request: missing creatorId");
            return ResponseEntity.badRequest().body(Map.of(
                    "message", "Missing required parameter: creatorId"
            ));
        }

        String creatorId = request.get("creatorId").toString();

        try {
            Lobby lobby = lobbyService.createLobby(creatorId);

            //Return success response with lobby details and invitation code
            Map<String, Object> response = new HashMap<>();
            response.put("lobby", lobby);
            response.put("invitationCode", lobby.getInvitationCode());
            response.put("players", lobbyService.getPlayersInLobby(lobby.getId()));

            LOGGER.info("Lobby created successfully with ID: " + lobby.getId());
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            LOGGER.severe("Error creating lobby: " + e.getMessage());
            return ResponseEntity.badRequest().body(Map.of(
                    "message", "Error creating lobby",
                    "error", e.getMessage()
            ));
        }
    }

    //POST to join a lobby using the invitation code
    @PostMapping("/join")
    public ResponseEntity<?> joinLobby(@RequestBody Map<String, Object> request) {
        LOGGER.info("Received request to join a lobby");

        if (!request.containsKey("playerId") || !request.containsKey("invitationCode")) {
            LOGGER.warning("Invalid request: missing playerId or invitationCode");
            return ResponseEntity.badRequest().body(Map.of(
                    "message", "Missing required parameters: playerId and invitationCode"
            ));
        }

        String playerId = request.get("playerId").toString();
        String invitationCode = request.get("invitationCode").toString();

        Map<String, Object> result = lobbyService.joinLobby(playerId, invitationCode);

        if (Boolean.TRUE.equals(result.get("success"))) {
            LOGGER.info("Player " + playerId + " joined lobby successfully");
            return ResponseEntity.ok(result);
        } else {
            LOGGER.warning("Failed to join lobby: " + result.get("message"));
            return ResponseEntity.badRequest().body(result);
        }
    }

    //POST to leave a lobby
    @PostMapping("/{lobbyId}/leave")
    public ResponseEntity<?> leaveLobby(
            @PathVariable Long lobbyId,
            @RequestBody Map<String, Object> request) {

        LOGGER.info("Received request to leave lobby: " + lobbyId);

        if (!request.containsKey("playerId")) {
            LOGGER.warning("Invalid request: missing playerId");
            return ResponseEntity.badRequest().body(Map.of(
                    "message", "Missing required parameter: playerId"
            ));
        }

        String playerId = request.get("playerId").toString();

        boolean success = lobbyService.leaveLobby(playerId, lobbyId);

        if (success) {
            LOGGER.info("Player " + playerId + " left lobby " + lobbyId + " successfully");
            return ResponseEntity.ok(Map.of(
                    "message", "Left lobby successfully"
            ));
        } else {
            LOGGER.warning("Failed to leave lobby " + lobbyId);
            return ResponseEntity.badRequest().body(Map.of(
                    "message", "Failed to leave lobby. Player may not be in the lobby."
            ));
        }
    }

    //POST to start a game from a lobby
    @PostMapping("/{lobbyId}/start")
    public ResponseEntity<?> startGame(
            @PathVariable Long lobbyId,
            @RequestBody Map<String, Object> request) {

        LOGGER.info("Received request to start game from lobby: " + lobbyId);

        if (!request.containsKey("creatorId")) {
            LOGGER.warning("Invalid request: missing creatorId");
            return ResponseEntity.badRequest().body(Map.of(
                    "message", "Missing required parameter: creatorId"
            ));
        }

        String creatorId = request.get("creatorId").toString();

        //Get lobby details
        Lobby lobby = lobbyService.findLobbyByCode(lobbyId.toString());
        if (lobby == null) {
            LOGGER.warning("Lobby with ID " + lobbyId + " not found");
            return ResponseEntity.badRequest().body(Map.of(
                    "message", "Lobby not found"
            ));
        }

        //Verify that the requester is the creator
        if (!creatorId.equals(lobby.getCreatorId())) {
            LOGGER.warning("Player " + creatorId + " is not the creator of lobby " + lobbyId);
            return ResponseEntity.badRequest().body(Map.of(
                    "message", "Only the lobby creator can start the game"
            ));
        }

        //Get players in the lobby
        List<String> players = lobbyService.getPlayersInLobby(lobby.getId());

        //Ensure we have enough players
        if (players.size() < 2) {
            LOGGER.warning("Not enough players in lobby " + lobbyId + " to start a game");
            return ResponseEntity.badRequest().body(Map.of(
                    "message", "Need at least 2 players to start a game"
            ));
        }

        try {
            //Create a new game with the players
            GameService.GameState gameState = gameService.createGame(players);

            //Update lobby with game ID and mark as inactive
            lobbyService.startGame(lobby.getId(), gameState.getGameId());

            //Return success response with game details
            Map<String, Object> response = new HashMap<>();
            response.put("message", "Game started successfully");
            response.put("gameId", gameState.getGameId());
            response.put("players", gameState.getPlayers());
            response.put("firstPlayer", gameState.getCurrentPlayer());
            response.put("topCard", gameState.getTopCard());

            LOGGER.info("Game started successfully from lobby " + lobbyId);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            LOGGER.severe("Error starting game: " + e.getMessage());
            return ResponseEntity.badRequest().body(Map.of(
                    "message", "Error starting game",
                    "error", e.getMessage()
            ));
        }
    }
}