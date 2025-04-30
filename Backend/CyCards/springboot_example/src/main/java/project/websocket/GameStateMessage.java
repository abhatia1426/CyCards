package project.websocket;
//
//import project.Game.Game;
//import project.user.User;
//
//import java.util.List;
//import java.util.stream.Collectors;
//
public class GameStateMessage {
}
//    private String type = "GAME_STATE_UPDATE";
//    private Long gameId;
//    private String status;
//    private Long currentPlayerId;
//    private List<String> playerUsernames;
//
//    public GameStateMessage(Game game) {
//        this.gameId = game.getId();
//        this.status = game.getStatus().toString();
//        this.currentPlayerId = game.getCurrentPlayerId();
//        this.playerUsernames = game.getPlayers() != null ?
//                game.getPlayers().stream().map(User::getUsername).collect(Collectors.toList()) :
//                List.of();
//    }
//
//    public GameStateMessage() {}
//
//    public String getType() { return type; }
//    public void setType(String type) { this.type = type; }
//    public Long getGameId() { return gameId; }
//    public void setGameId(Long gameId) { this.gameId = gameId; }
//    public String getStatus() { return status; }
//    public void setStatus(String status) { this.status = status; }
//    public Long getCurrentPlayerId() { return currentPlayerId; }
//    public void setCurrentPlayerId(Long currentPlayerId) { this.currentPlayerId = currentPlayerId; }
//    public List<String> getPlayerUsernames() { return playerUsernames; }
//    public void setPlayerUsernames(List<String> playerUsernames) { this.playerUsernames = playerUsernames; }
//}