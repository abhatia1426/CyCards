package project.game;

import jakarta.persistence.*;
import com.fasterxml.jackson.annotation.JsonIgnore;
import project.card.Card;
import project.card.CardColor;
import project.card.CardType;
import project.user.User;

/**
 * Entity representing a card in a player's hand in the UNO game.
 * This maps players to their cards.
 */
@Entity
@Table(name = "player_cards")
public class PlayerCard {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne
    @JoinColumn(name = "card_id", nullable = false)
    private Card card;

    @Column(name = "game_id", nullable = false)
    private Long gameId;

    @Column(name = "position_in_hand")
    private Integer positionInHand;

    // Default constructor
    public PlayerCard() {
    }

    // Constructor with parameters
    public PlayerCard(User user, Card card, Long gameId) {
        this.user = user;
        this.card = card;
        this.gameId = gameId;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public Card getCard() {
        return card;
    }

    public void setCard(Card card) {
        this.card = card;
    }

    public Long getGameId() {
        return gameId;
    }

    public void setGameId(Long gameId) {
        this.gameId = gameId;
    }

    public Integer getPositionInHand() {
        return positionInHand;
    }

    public void setPositionInHand(Integer positionInHand) {
        this.positionInHand = positionInHand;
    }

    // Convenience methods

    /**
     * Gets the user ID of the player who holds this card.
     * @return User ID
     */
    @JsonIgnore
    public Long getUserId() {
        return user != null ? user.getId() : null;
    }

    /**
     * Gets the username of the player who holds this card.
     * @return Username
     */
    public String getUsername() {
        return user != null ? user.getUsername() : null;
    }

    /**
     * Gets the card type.
     * @return Card type
     */
    public CardType getCardType() {
        return card != null ? card.getType() : null;
    }

    /**
     * Gets the card color.
     * @return Card color
     */
    public CardColor getCardColor() {
        return card != null ? card.getColor() : null;
    }

    /**
     * Gets the card value (for number cards).
     * @return Card value
     */
    public String getCardValue() {
        return card != null ? card.getValue() : null;
    }

    /**
     * Gets the card ID.
     * @return Card ID
     */
    public Long getCardId() {
        return card != null ? card.getId() : null;
    }

    /**
     * Checks if this card can be played on the given top card.
     * @param topCard The top card on the discard pile
     * @return true if this card can be played, false otherwise
     */
    public boolean canPlayOnTopCard(Card topCard) {
        return card != null && topCard != null && card.canPlayOn(topCard);
    }

    @Override
    public String toString() {
        return "PlayerCard{" +
                "id=" + id +
                ", userId=" + (user != null ? user.getId() : null) +
                ", cardId=" + (card != null ? card.getId() : null) +
                ", gameId=" + gameId +
                '}';
    }
}