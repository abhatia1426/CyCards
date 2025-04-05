package project.game;

import jakarta.persistence.*;
import project.user.User;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

@Entity
@Table(name = "games")
public class Game {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "creator_id", nullable = false)
    private User creator;

    @ManyToMany
    @JoinTable(
            name = "game_players",
            joinColumns = @JoinColumn(name = "game_id"),
            inverseJoinColumns = @JoinColumn(name = "user_id")
    )
    private List<User> players = new ArrayList<>();

    @Enumerated(EnumType.STRING)
    private Status status;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "current_player_id")
    private Long currentPlayerId;

    @Column(name = "direction")
    private boolean directionClockwise = true;

    @Column(name = "uno_called")
    private boolean unoCalled = false;

    @Column(name = "invitation_code", unique = true)
    private String invitationCode;

    public enum Status {
        WAITING, IN_PROGRESS, COMPLETED
    }

    public Game() {
        this.createdAt = LocalDateTime.now();
        this.status = Status.WAITING;
        this.invitationCode = generateInvitationCode();
    }

    public Game(User creator) {
        this();
        this.creator = creator;
    }

    private String generateInvitationCode() {
        Random random = new Random();
        String code;
        do {
            code = String.format("%06d", random.nextInt(1000000));
        } while (isCodeTaken(code));
        return code;
    }

    private boolean isCodeTaken(String code) {
        return false; // Simplified for now
    }

    public boolean canJoin() {
        return status == Status.WAITING && players.size() < 4;
    }

    public boolean canStart() {
        return status == Status.WAITING && players.size() >= 1;
    }

    public boolean startGame() {
        if (!canStart()) {
            return false;
        }
        status = Status.IN_PROGRESS;
        if (!players.contains(creator)) {
            players.add(creator);
        }
        currentPlayerId = creator.getId();
        return true;
    }

    public Long nextTurn() {
        int currentIndex = getCurrentPlayerIndex();
        int nextIndex = calculateNextIndex(currentIndex);
        currentPlayerId = players.get(nextIndex).getId();
        return currentPlayerId; // Return the new current player's ID
    }

    public void skipTurn() {
        nextTurn();
        nextTurn();
    }

    public void reverseDirection() {
        directionClockwise = !directionClockwise;
        nextTurn();
    }

    public boolean isCreator(Long userId) {
        return creator.getId().equals(userId);
    }

    public boolean hasPlayer(Long userId) {
        return players.stream().anyMatch(p -> p.getId().equals(userId)) || creator.getId().equals(userId);
    }

    public boolean isCurrentPlayer(Long userId) {
        return currentPlayerId != null && currentPlayerId.equals(userId);
    }

    public void completeGame(Long winnerId) {
        this.status = Status.COMPLETED;
        this.currentPlayerId = winnerId;
    }

    private int getCurrentPlayerIndex() {
        if (currentPlayerId == null) return -1;
        for (int i = 0; i < players.size(); i++) {
            if (players.get(i).getId().equals(currentPlayerId)) {
                return i;
            }
        }
        return -1;
    }

    private int calculateNextIndex(int currentIndex) {
        if (currentIndex == -1) return 0;
        int size = players.size();
        if (directionClockwise) {
            return (currentIndex + 1) % size;
        } else {
            return (currentIndex - 1 + size) % size;
        }
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public User getCreator() { return creator; }
    public void setCreator(User creator) { this.creator = creator; }
    public List<User> getPlayers() { return players; }
    public void setPlayers(List<User> players) { this.players = players; }
    public Status getStatus() { return status; }
    public void setStatus(Status status) { this.status = status; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public Long getCurrentPlayerId() { return currentPlayerId; }
    public void setCurrentPlayerId(Long currentPlayerId) { this.currentPlayerId = currentPlayerId; }
    public boolean isDirectionClockwise() { return directionClockwise; }
    public void setDirectionClockwise(boolean directionClockwise) { this.directionClockwise = directionClockwise; }
    public boolean getUnoCalled() { return unoCalled; }
    public void setUnoCalled(boolean unoCalled) { this.unoCalled = unoCalled; }
    public String getInvitationCode() { return invitationCode; }
    public void setInvitationCode(String invitationCode) { this.invitationCode = invitationCode; }
}