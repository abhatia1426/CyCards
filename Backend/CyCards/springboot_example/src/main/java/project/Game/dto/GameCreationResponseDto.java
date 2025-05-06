package project.Game.dto;

import project.Game.Game;
import project.user.User;

import java.util.List;
import java.util.stream.Collectors;

public class GameCreationResponseDto {
    private Long gameId;
    private String invitationCode;
    private String status;
    private String creatorUsername;
    private List<String> playerUsernames; // Initially just the creator

    public GameCreationResponseDto(Game game) {
        this.gameId = game.getId();
        this.invitationCode = game.getInvitationCode();
        this.status = game.getStatus().toString();
        if (game.getCreator() != null) {
            this.creatorUsername = game.getCreator().getUsername();
        }
        if (game.getPlayers() != null) {
            this.playerUsernames = game.getPlayers().stream()
                    .map(User::getUsername)
                    .collect(Collectors.toList());
        } else {
            this.playerUsernames = List.of();
        }
    }

    public Long getGameId() { return gameId; }
    public void setGameId(Long gameId) { this.gameId = gameId; }
    public String getInvitationCode() { return invitationCode; }
    public void setInvitationCode(String invitationCode) { this.invitationCode = invitationCode; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getCreatorUsername() { return creatorUsername; }
    public void setCreatorUsername(String creatorUsername) { this.creatorUsername = creatorUsername; }
    public List<String> getPlayerUsernames() { return playerUsernames; }
    public void setPlayerUsernames(List<String> playerUsernames) { this.playerUsernames = playerUsernames; }
}