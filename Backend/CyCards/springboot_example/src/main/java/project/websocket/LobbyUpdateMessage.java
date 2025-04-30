package project.websocket;
//
//import project.game.Game;
//import project.user.User;
//
//import java.util.List;
//import java.util.stream.Collectors;

public class LobbyUpdateMessage {
}
//    private String type;
//    private Long id;
//    private String invitationCode;
//    private String creatorUsername;
//    private int playerCount;
//    private List<String> playerUsernames;
//
//    public LobbyUpdateMessage(String type, Game game) {
//        this.type = type;
//        this.id = game.getId();
//        this.invitationCode = game.getInvitationCode();
//        this.creatorUsername = game.getCreator() != null ? game.getCreator().getUsername() : null;
//        this.playerCount = game.getPlayers() != null ? game.getPlayers().size() : 0;
//        this.playerUsernames = game.getPlayers() != null ?
//                game.getPlayers().stream().map(User::getUsername).collect(Collectors.toList()) :
//                List.of();
//    }
//
//    public String getType() { return type; }
//    public void setType(String type) { this.type = type; }
//    public Long getId() { return id; }
//    public void setId(Long id) { this.id = id; }
//    public String getInvitationCode() { return invitationCode; }
//    public void setInvitationCode(String invitationCode) { this.invitationCode = invitationCode; }
//    public String getCreatorUsername() { return creatorUsername; }
//    public void setCreatorUsername(String creatorUsername) { this.creatorUsername = creatorUsername; }
//    public int getPlayerCount() { return playerCount; }
//    public void setPlayerCount(int playerCount) { this.playerCount = playerCount; }
//    public List<String> getPlayerUsernames() { return playerUsernames; }
//    public void setPlayerUsernames(List<String> playerUsernames) { this.playerUsernames = playerUsernames; }
//}