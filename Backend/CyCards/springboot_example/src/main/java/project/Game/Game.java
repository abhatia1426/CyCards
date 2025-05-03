package project.Game;
//
//import jakarta.persistence.*;
//import project.user.User;
//
//import java.time.LocalDateTime;
//import java.util.ArrayList;
//import java.util.Collections;
//import java.util.List;
//import java.util.Objects;
//import java.util.Random;
//
//@Entity
//@Table(name = "games")
public class Game {
}
//
//
//
//    public enum Status {
//        WAITING, IN_PROGRESS, COMPLETED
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
//    private List<User> players = new ArrayList<>();
//
//    @Enumerated(EnumType.STRING)
//    @Column(nullable = false)
//    private Status status;
//
//    @Column(name = "created_at", nullable = false)
//    private LocalDateTime createdAt;
//
//    @Column(name = "current_player_id")
//    private Long currentPlayerId;
//
//    @Column(name = "direction")
//    private boolean directionClockwise = true;
//
//    @Column(name = "uno_called")
//    private boolean unoCalled = false;
//
//    @Column(name = "invitation_code", unique = true, nullable = false)
//    private String invitationCode;
//
//    public Game() {
//        this.createdAt = LocalDateTime.now();
//        this.status = Status.WAITING;
//    }
//
//    public Game(User creator, String invitationCode) {
//        this();
//        Objects.requireNonNull(creator, "Game creator cannot be null");
//        Objects.requireNonNull(invitationCode, "Invitation code cannot be null");
//        this.creator = creator;
//        this.invitationCode = invitationCode;
//        this.players.add(creator);
//    }
//
//    public boolean canJoin() {
//        return this.status == Status.WAITING && this.players.size() < 4;
//    }
//
//    public boolean canStart() {
//        return this.status == Status.WAITING && this.players.size() == 4;
//    }
//
//    public boolean startGame() {
//        if (!canStart()) {
//            return false;
//        }
//        this.status = Status.IN_PROGRESS;
//        this.currentPlayerId = this.creator.getId();
//        return true;
//    }
//
//    public Long nextTurn() {
//        if (this.players.isEmpty() || this.currentPlayerId == null) {
//            return null;
//        }
//        int currentIndex = getCurrentPlayerIndex();
//        if (currentIndex == -1) {
//            this.currentPlayerId = this.players.get(0).getId();
//            return this.currentPlayerId;
//        }
//
//        int nextIndex = calculateNextIndex(currentIndex);
//        this.currentPlayerId = players.get(nextIndex).getId();
//        return this.currentPlayerId;
//    }
//
//    public void skipTurn() {
//        nextTurn();
//        nextTurn();
//    }
//
//    public void reverseDirection() {
//        this.directionClockwise = !this.directionClockwise;
//    }
//
//    private int getCurrentPlayerIndex() {
//        for (int i = 0; i < players.size(); i++) {
//            if (players.get(i).getId().equals(this.currentPlayerId)) {
//                return i;
//            }
//        }
//        return -1;
//    }
//
//    private int calculateNextIndex(int currentIndex) {
//        int size = players.size();
//        if (size == 0) return -1;
//
//        int step = directionClockwise ? 1 : -1;
//        return (currentIndex + step + size) % size;
//    }
//
//    public boolean isCreator(Long userId) {
//        return this.creator != null && this.creator.getId().equals(userId);
//    }
//
//    public boolean hasPlayer(Long userId) {
//        if (userId == null) return false;
//        return this.players.stream().anyMatch(p -> p.getId().equals(userId));
//    }
//
//    public boolean isCurrentPlayer(Long userId) {
//        return this.currentPlayerId != null && this.currentPlayerId.equals(userId);
//    }
//
//    public void completeGame(Long winnerId) {
//        this.status = Status.COMPLETED;
//        this.currentPlayerId = winnerId;
//    }
//
//    public Long getId() { return id; }
//    public void setId(Long id) { this.id = id; }
//    public User getCreator() { return creator; }
//    public void setCreator(User creator) { this.creator = creator; }
//    public List<User> getPlayers() { return players; }
//    public void setPlayers(List<User> players) { this.players = players; }
//    public Status getStatus() { return status; }
//    public void setStatus(Status status) { this.status = status; }
//    public LocalDateTime getCreatedAt() { return createdAt; }
//    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
//    public Long getCurrentPlayerId() { return currentPlayerId; }
//    public void setCurrentPlayerId(Long currentPlayerId) { this.currentPlayerId = currentPlayerId; }
//    public boolean isDirectionClockwise() { return directionClockwise; }
//    public void setDirectionClockwise(boolean directionClockwise) { this.directionClockwise = directionClockwise; }
//    public boolean getUnoCalled() { return unoCalled; }
//    public void setUnoCalled(boolean unoCalled) { this.unoCalled = unoCalled; }
//    public String getInvitationCode() { return invitationCode; }
//    public void setInvitationCode(String invitationCode) { this.invitationCode = invitationCode; }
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