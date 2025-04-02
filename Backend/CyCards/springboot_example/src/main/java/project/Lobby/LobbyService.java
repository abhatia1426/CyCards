package project.Lobby;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.logging.Logger;

@Service
public class LobbyService {

    private static final Logger LOGGER = Logger.getLogger(LobbyService.class.getName());

    @Autowired
    private LobbyRepository lobbyRepository;

    private final Map<Long, List<String>> lobbyPlayers = new HashMap<>();

    //Generate a unique invitation code
    public String generateInvitationCode() {
        Random random = new Random();
        String code;

        //Keep generating until we find a unique code
        do {
            code = String.format("%06d", random.nextInt(1000000));
        } while (lobbyRepository.findByInvitationCode(code) != null);

        return code;
    }

    //Create a new lobby
    public Lobby createLobby(String creatorId) {
        LOGGER.info("Creating new lobby for creator: " + creatorId);

        String invitationCode = generateInvitationCode();
        Lobby lobby = new Lobby(invitationCode, creatorId);

        //Save the lobby
        lobby = lobbyRepository.save(lobby);

        //Initialize the player list with the creator
        List<String> players = new ArrayList<>();
        players.add(creatorId);
        lobbyPlayers.put(lobby.getId(), players);

        LOGGER.info("Created lobby with ID: " + lobby.getId() + " and invitation code: " + invitationCode);
        return lobby;
    }

    //Join a lobby
    public Map<String, Object> joinLobby(String playerId, String invitationCode) {
        LOGGER.info("Player " + playerId + " attempting to join lobby with code: " + invitationCode);

        Map<String, Object> result = new HashMap<>();
        Lobby lobby = lobbyRepository.findByInvitationCode(invitationCode);

        if (lobby == null) {
            LOGGER.warning("Lobby with invitation code " + invitationCode + " not found");
            result.put("success", false);
            result.put("message", "Lobby not found");
            return result;
        }

        if (!lobby.isActive()) {
            LOGGER.warning("Lobby with invitation code " + invitationCode + " is not active");
            result.put("success", false);
            result.put("message", "Lobby is not active");
            return result;
        }

        //Get the player list
        List<String> players = lobbyPlayers.get(lobby.getId());
        if (players == null) {
            players = new ArrayList<>();
            lobbyPlayers.put(lobby.getId(), players);
        }

        //Check if player is already in the lobby
        if (players.contains(playerId)) {
            LOGGER.info("Player " + playerId + " is already in lobby " + lobby.getId());
            result.put("success", true);
            result.put("message", "Already in lobby");
            result.put("lobby", lobby);
            result.put("players", players);
            return result;
        }

        //Check if lobby is full
        if (players.size() >= lobby.getMaxPlayers()) {
            LOGGER.warning("Lobby " + lobby.getId() + " is full");
            result.put("success", false);
            result.put("message", "Lobby is full");
            return result;
        }

        //Add player to the lobby
        players.add(playerId);

        LOGGER.info("Player " + playerId + " joined lobby " + lobby.getId() + " successfully");
        result.put("success", true);
        result.put("message", "Joined lobby successfully");
        result.put("lobby", lobby);
        result.put("players", players);

        return result;
    }

    //Leave a lobby
    public boolean leaveLobby(String playerId, Long lobbyId) {
        LOGGER.info("Player " + playerId + " leaving lobby " + lobbyId);

        //Get the player list
        List<String> players = lobbyPlayers.get(lobbyId);
        if (players == null || !players.contains(playerId)) {
            LOGGER.warning("Player " + playerId + " is not in lobby " + lobbyId);
            return false;
        }

        //Remove player from the lobby
        players.remove(playerId);

        //If lobby is empty, remove it from the map
        if (players.isEmpty()) {
            lobbyPlayers.remove(lobbyId);

            Lobby lobby = lobbyRepository.findById(lobbyId).orElse(null);
            if (lobby != null) {
                lobby.setActive(false);
                lobbyRepository.save(lobby);
            }
        }

        LOGGER.info("Player " + playerId + " left lobby " + lobbyId + " successfully");
        return true;
    }

    //Get players in a lobby
    public List<String> getPlayersInLobby(Long lobbyId) {
        List<String> players = lobbyPlayers.get(lobbyId);
        return players != null ? new ArrayList<>(players) : new ArrayList<>();
    }

    //Get all active lobbies
    public List<Lobby> getActiveLobbies() {
        return lobbyRepository.findByIsActiveTrue();
    }

    //Find a lobby by invitation code
    public Lobby findLobbyByCode(String invitationCode) {
        return lobbyRepository.findByInvitationCode(invitationCode);
    }

    //Start a game from a lobby
    public void startGame(Long lobbyId, String gameId) {
        LOGGER.info("Starting game " + gameId + " from lobby " + lobbyId);

        Lobby lobby = lobbyRepository.findById(lobbyId).orElse(null);
        if (lobby != null) {
            lobby.setGameId(gameId);
            lobby.setActive(false); // Lobby is no longer active once game starts
            lobbyRepository.save(lobby);
            LOGGER.info("Game started successfully. Lobby marked as inactive.");
        } else {
            LOGGER.warning("Failed to start game. Lobby " + lobbyId + " not found.");
        }
    }
}