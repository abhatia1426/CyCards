package project.Game.dto;

import project.Game.Game;
import project.user.User;
import project.card.CardColor;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class GameStateDto {
    private Long gameId;
    private String invitationCode;
    private String status;
    private CardDto currentTopCard;
    private CardColor chosenWildColor; // Explicitly the chosen color for the wild top card
    private String currentPlayerUsername;
    private List<String> playerOrder; // Usernames in order of play
    private boolean directionClockwise;
    private Map<String, Integer> playerCardCounts;
    private String message; // e.g., "Game Started! It's Player X's turn."

    public GameStateDto(Game game, String message) {
        this.gameId = game.getId();
        this.invitationCode = game.getInvitationCode();
        this.status = game.getStatus().toString();
        if (game.getCurrentTopCard() != null) {
            // When sending game state, the currentTopCard's "active color" is the chosenWildColor if set
            this.currentTopCard = new CardDto(game.getCurrentTopCard(), game.getChosenWildColor());
        }
        this.chosenWildColor = game.getChosenWildColor(); // The specific color chosen for a wild
        if (game.getCurrentPlayer() != null) {
            this.currentPlayerUsername = game.getCurrentPlayer().getUsername();
        }
        this.directionClockwise = game.isDirectionClockwise();
        if (game.getPlayers() != null) {
            // Note: This playerOrder might need to be calculated based on current player and direction
            // For now, just listing them.
            this.playerOrder = game.getPlayers().stream().map(User::getUsername).collect(Collectors.toList());
            // Card counts will be set after hands are dealt and saved
        }
        this.message = message;
    }

    public Long getGameId() { return gameId; }
    public void setGameId(Long gameId) { this.gameId = gameId; }
    public String getInvitationCode() { return invitationCode; }
    public void setInvitationCode(String invitationCode) { this.invitationCode = invitationCode; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public CardDto getCurrentTopCard() { return currentTopCard; }
    public void setCurrentTopCard(CardDto currentTopCard) { this.currentTopCard = currentTopCard; }
    public CardColor getChosenWildColor() { return chosenWildColor; }
    public void setChosenWildColor(CardColor chosenWildColor) { this.chosenWildColor = chosenWildColor; }
    public String getCurrentPlayerUsername() { return currentPlayerUsername; }
    public void setCurrentPlayerUsername(String currentPlayerUsername) { this.currentPlayerUsername = currentPlayerUsername; }
    public List<String> getPlayerOrder() { return playerOrder; }
    public void setPlayerOrder(List<String> playerOrder) { this.playerOrder = playerOrder; }
    public boolean isDirectionClockwise() { return directionClockwise; }
    public void setDirectionClockwise(boolean directionClockwise) { this.directionClockwise = directionClockwise; }
    public Map<String, Integer> getPlayerCardCounts() { return playerCardCounts; }
    public void setPlayerCardCounts(Map<String, Integer> playerCardCounts) { this.playerCardCounts = playerCardCounts; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
}