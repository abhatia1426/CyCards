package project.Game.dto;

import project.Game.Game;
import project.user.User;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public class LobbyUpdateDto {
    private Long gameId;
    private String invitationCode;
    private String status;
    private List<String> playerUsernames;
    private String creatorUsername;
    private int playerCount;
    private int maxPlayers;
    private String message; // Optional message, e.g., "Player X joined"

    public LobbyUpdateDto(Game game, String message) {
        this.gameId = game.getId();
        this.invitationCode = game.getInvitationCode();
        this.status = game.getStatus().toString();
        if (game.getPlayers() != null) {
            this.playerUsernames = game.getPlayers().stream()
                    .map(User::getUsername)
                    .collect(Collectors.toList());
            this.playerCount = game.getPlayers().size();
        } else {
            this.playerUsernames = List.of();
            this.playerCount = 0;
        }
        if (game.getCreator() != null) {
            this.creatorUsername = game.getCreator().getUsername();
        }
        this.maxPlayers = 4; // Assuming MAX_PLAYERS is 4
        this.message = message;
    }

    public Long getGameId() { return gameId; }
    public void setGameId(Long gameId) { this.gameId = gameId; }
    public String getInvitationCode() { return invitationCode; }
    public void setInvitationCode(String invitationCode) { this.invitationCode = invitationCode; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public List<String> getPlayerUsernames() { return playerUsernames; }
    public void setPlayerUsernames(List<String> playerUsernames) { this.playerUsernames = playerUsernames; }
    public String getCreatorUsername() { return creatorUsername; }
    public void setCreatorUsername(String creatorUsername) { this.creatorUsername = creatorUsername; }
    public int getPlayerCount() { return playerCount; }
    public void setPlayerCount(int playerCount) { this.playerCount = playerCount; }
    public int getMaxPlayers() { return maxPlayers; }
    public void setMaxPlayers(int maxPlayers) { this.maxPlayers = maxPlayers; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
}