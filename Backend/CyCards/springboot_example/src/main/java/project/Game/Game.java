package project.Game;

import jakarta.persistence.*;
import com.fasterxml.jackson.annotation.JsonIgnore;
import project.card.Card;
import project.card.CardColor;
import project.user.User;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Entity representing a game session in the UNO card game.
 */
@Entity
@Table(name = "games")
public class Game {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "invitation_code", nullable = false, unique = true)
    private String invitationCode;

    @ManyToOne
    @JoinColumn(name = "creator_id", nullable = false)
    private User creator;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "started_at")
    private LocalDateTime startedAt;

    @Column(name = "ended_at")
    private LocalDateTime endedAt;

    @Column(name = "current_player_id")
    private Long currentPlayerId;

    @Column(name = "current_direction")
    @Enumerated(EnumType.STRING)
    private Direction currentDirection = Direction.CLOCKWISE;

    @Column(name = "current_color")
    @Enumerated(EnumType.STRING)
    private CardColor currentColor;

    @Column(name = "status")
    @Enumerated(EnumType.STRING)
    private GameStatus status = GameStatus.WAITING;

    @Column(name = "winner_id")
    private Long winnerId;

    @ManyToMany
    @JoinTable(
            name = "game_players",
            joinColumns = @JoinColumn(name = "game_id"),
            inverseJoinColumns = @JoinColumn(name = "user_id")
    )
    private List<User> players = new ArrayList<>();

    @Column(name = "max_players")
    private int maxPlayers = 4;

    @Column(name = "current_player_index")
    private int currentPlayerIndex = 0;

    // Default constructor
    public Game() {
        this.invitationCode = generateInvitationCode();
        this.createdAt = LocalDateTime.now();
    }

    // Constructor with creator
    public Game(User creator) {
        this.creator = creator;
        this.invitationCode = generateInvitationCode();
        this.createdAt = LocalDateTime.now();
        this.players.add(creator);
    }

    // Direction enum
    public enum Direction {
        CLOCKWISE,
        COUNTER_CLOCKWISE
    }

    // Game status enum
    public enum GameStatus {
        WAITING,
        IN_PROGRESS,
        COMPLETED,
        CANCELLED
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getInvitationCode() {
        return invitationCode;
    }

    public void setInvitationCode(String invitationCode) {
        this.invitationCode = invitationCode;
    }

    public User getCreator() {
        return creator;
    }

    public void setCreator(User creator) {
        this.creator = creator;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getStartedAt() {
        return startedAt;
    }

    public void setStartedAt(LocalDateTime startedAt) {
        this.startedAt = startedAt;
    }

    public LocalDateTime getEndedAt() {
        return endedAt;
    }

    public void setEndedAt(LocalDateTime endedAt) {
        this.endedAt = endedAt;
    }

    public Long getCurrentPlayerId() {
        return currentPlayerId;
    }

    public void setCurrentPlayerId(Long currentPlayerId) {
        this.currentPlayerId = currentPlayerId;
    }

    public Direction getCurrentDirection() {
        return currentDirection;
    }

    public void setCurrentDirection(Direction currentDirection) {
        this.currentDirection = currentDirection;
    }

    public CardColor getCurrentColor() {
        return currentColor;
    }

    public void setCurrentColor(CardColor currentColor) {
        this.currentColor = currentColor;
    }

    public GameStatus getStatus() {
        return status;
    }

    public void setStatus(GameStatus status) {
        this.status = status;
    }

    public Long getWinnerId() {
        return winnerId;
    }

    public void setWinnerId(Long winnerId) {
        this.winnerId = winnerId;
    }

    public List<User> getPlayers() {
        return players;
    }

    public void setPlayers(List<User> players) {
        this.players = players;
    }

    public int getMaxPlayers() {
        return maxPlayers;
    }

    public void setMaxPlayers(int maxPlayers) {
        this.maxPlayers = maxPlayers;
    }

    public int getCurrentPlayerIndex() {
        return currentPlayerIndex;
    }

    public void setCurrentPlayerIndex(int currentPlayerIndex) {
        this.currentPlayerIndex = currentPlayerIndex;
    }

    // Helper methods
    @JsonIgnore
    public boolean isCreator(Long userId) {
        return creator != null && creator.getId().equals(userId);
    }

    @JsonIgnore
    public boolean isCurrentPlayer(Long userId) {
        return currentPlayerId != null && currentPlayerId.equals(userId);
    }

    @JsonIgnore
    public boolean hasPlayer(Long userId) {
        return players.stream().anyMatch(player -> player.getId().equals(userId));
    }

    @JsonIgnore
    public boolean canStart() {
        return status == GameStatus.WAITING && players.size() >= 2;
    }

    @JsonIgnore
    public boolean canJoin() {
        return status == GameStatus.WAITING && players.size() < maxPlayers;
    }

    @JsonIgnore
    public boolean isWinner(Long userId) {
        return winnerId != null && winnerId.equals(userId);
    }

    /**
     * Adds a player to the game.
     * @param player The player to add
     * @return true if the player was added, false if the game is full or already started
     */
    public boolean addPlayer(User player) {
        if (canJoin() && !hasPlayer(player.getId())) {
            players.add(player);
            return true;
        }
        return false;
    }

    /**
     * Starts the game.
     * @return true if the game was started, false if it can't be started
     */
    public boolean startGame() {
        if (canStart()) {
            status = GameStatus.IN_PROGRESS;
            startedAt = LocalDateTime.now();
            currentPlayerIndex = 0;
            currentPlayerId = players.get(currentPlayerIndex).getId();
            return true;
        }
        return false;
    }

    /**
     * Ends the game with a winner.
     * @param winnerId The ID of the winning player
     */
    public void endGame(Long winnerId) {
        status = GameStatus.COMPLETED;
        endedAt = LocalDateTime.now();
        this.winnerId = winnerId;
    }

    /**
     * Advances to the next player's turn.
     * @return The ID of the next player
     */
    public Long nextPlayer() {
        if (currentDirection == Direction.CLOCKWISE) {
            currentPlayerIndex = (currentPlayerIndex + 1) % players.size();
        } else {
            currentPlayerIndex = (currentPlayerIndex - 1 + players.size()) % players.size();
        }
        currentPlayerId = players.get(currentPlayerIndex).getId();
        return currentPlayerId;
    }

    /**
     * Skips the next player's turn.
     * @return The ID of the player after the skipped one
     */
    public Long skipPlayer() {
        // Skip one player by calling nextPlayer() twice
        nextPlayer();
        return nextPlayer();
    }

    /**
     * Reverses the direction of play.
     */
    public void reverseDirection() {
        if (currentDirection == Direction.CLOCKWISE) {
            currentDirection = Direction.COUNTER_CLOCKWISE;
        } else {
            currentDirection = Direction.CLOCKWISE;
        }
    }

    /**
     * Generates a random invitation code.
     * @return A random 6-character invitation code
     */
    private String generateInvitationCode() {
        return UUID.randomUUID().toString().substring(0, 6).toUpperCase();
    }
}