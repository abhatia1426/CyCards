package project.Game;
//
//import jakarta.persistence.*;
//import project.user.User;
//import project.card.Card;
//import project.card.CardColor;
//
//import java.time.LocalDateTime;
//import java.util.HashSet;
//import java.util.Set;
//import java.util.Objects;
//
//@Entity
//@Table(name = "games")
public class Game {
}
//
//    public enum Status {
//        WAITING,    // Lobby phase, waiting for players
//        IN_PROGRESS,// Game actively being played
//        COMPLETED   // Game has finished
//    }
//
//    @Id
//    @GeneratedValue(strategy = GenerationType.IDENTITY)
//    private Long id;
//
//    @ManyToOne(optional = false)
//    @JoinColumn(name = "creator_id", nullable = false)
//    private User creator;
//
//    @ManyToMany(fetch = FetchType.EAGER)
//    @JoinTable(
//            name = "game_players",
//            joinColumns = @JoinColumn(name = "game_id"),
//            inverseJoinColumns = @JoinColumn(name = "user_id")
//    )
//    private Set<User> players = new HashSet<>();
//
//    @Enumerated(EnumType.STRING)
//    @Column(nullable = false)
//    private Status status;
//
//    @Column(name = "created_at", nullable = false, updatable = false)
//    private LocalDateTime createdAt;
//
//    @Column(name = "started_at")
//    private LocalDateTime startedAt;
//
//    @Column(name = "completed_at")
//    private LocalDateTime completedAt;
//
//    @ManyToOne
//    @JoinColumn(name = "current_player_id")
//    private User currentPlayer;
//
//    @Column(name = "direction_clockwise", nullable = false)
//    private boolean directionClockwise = true;
//
//    @Column(name = "invitation_code", unique = true, nullable = false, length = 6)
//    private String invitationCode;
//
//    @ManyToOne
//    @JoinColumn(name = "current_top_card_id")
//    private Card currentTopCard;
//
//    @Enumerated(EnumType.STRING)
//    @Column(name = "chosen_wild_color", nullable = true)
//    private CardColor chosenWildColor;
//
//    public Game() {
//        this.createdAt = LocalDateTime.now();
//        this.status = Status.WAITING;
//    }
//
//    public Game(User creator, String invitationCode) {
//        this(); // Call default constructor
//        Objects.requireNonNull(creator, "Game creator cannot be null");
//        Objects.requireNonNull(invitationCode, "Invitation code cannot be null");
//        this.creator = creator;
//        this.invitationCode = invitationCode;
//        this.players.add(creator);
//    }
//
//
//    public Long getId() { return id; }
//    public void setId(Long id) { this.id = id; }
//
//    public User getCreator() { return creator; }
//    public void setCreator(User creator) { this.creator = creator; }
//
//    public Set<User> getPlayers() { return players; }
//    public void setPlayers(Set<User> players) { this.players = players; }
//
//    public Status getStatus() { return status; }
//    public void setStatus(Status status) { this.status = status; }
//
//    public LocalDateTime getCreatedAt() { return createdAt; }
//
//    public LocalDateTime getStartedAt() { return startedAt; }
//    public void setStartedAt(LocalDateTime startedAt) { this.startedAt = startedAt; }
//
//    public LocalDateTime getCompletedAt() { return completedAt; }
//    public void setCompletedAt(LocalDateTime completedAt) { this.completedAt = completedAt; }
//
//    public User getCurrentPlayer() { return currentPlayer; }
//    public void setCurrentPlayer(User currentPlayer) { this.currentPlayer = currentPlayer; }
//
//    public boolean isDirectionClockwise() { return directionClockwise; }
//    public void setDirectionClockwise(boolean directionClockwise) { this.directionClockwise = directionClockwise; }
//
//    public String getInvitationCode() { return invitationCode; }
//    public void setInvitationCode(String invitationCode) { this.invitationCode = invitationCode; }
//
//    public Card getCurrentTopCard() { return currentTopCard; }
//    public void setCurrentTopCard(Card currentTopCard) { this.currentTopCard = currentTopCard; }
//
//    public CardColor getChosenWildColor() { return chosenWildColor; }
//    public void setChosenWildColor(CardColor chosenWildColor) { this.chosenWildColor = chosenWildColor; }
//
//
//    public boolean hasPlayer(User user) {
//        if (user == null || user.getId() == 0) return false; // Check if user or ID is valid
//        return this.players.stream().anyMatch(p -> p.getId() == user.getId());
//    }
//
//    public boolean isCreator(User user) {
//        return this.creator != null && user != null && this.creator.getId() == user.getId();
//    }
//
//    @Override
//    public boolean equals(Object o) {
//        if (this == o) return true;
//        if (o == null || getClass() != o.getClass()) return false;
//        Game game = (Game) o;
//        return id != null && id.equals(game.id);
//    }
//
//    @Override
//    public int hashCode() {
//        return id != null ? id.hashCode() : getClass().hashCode();
//    }
//}