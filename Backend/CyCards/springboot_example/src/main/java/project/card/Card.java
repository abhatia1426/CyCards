package project.card;

import jakarta.persistence.*;
import com.fasterxml.jackson.annotation.JsonIgnore;

/**
 * Entity representing a card in the UNO card game.
 */
@Entity
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@Table(name = "cards")
public class Card {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private CardType type;

    @Enumerated(EnumType.STRING)
    private CardColor color;

    @Column(length = 10)
    private String value;  // For number cards, this is the number (0-9)

    @Column(name = "image_url")
    private String imageUrl;

    @Column(name = "is_discarded")
    private boolean discarded = false;

    @Column(name = "is_in_deck")
    private boolean inDeck = true;

    @JsonIgnore
    @Column(name = "game_id")
    private Long gameId;

    // Default constructor
    public Card() {
    }

    // Constructor for number cards
    public Card(CardColor color, CardType type, String value) {
        this.color = color;
        this.type = type;
        this.value = value;
        this.discarded = false;
        this.inDeck = true;
        this.imageUrl = generateImageUrl();
    }

    // Constructor for special cards (non-number)
    public Card(CardColor color, CardType type) {
        this.color = color;
        this.type = type;
        this.value = null;
        this.discarded = false;
        this.inDeck = true;
        this.imageUrl = generateImageUrl();
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public CardType getType() {
        return type;
    }

    public void setType(CardType type) {
        this.type = type;
        this.imageUrl = generateImageUrl();
    }

    public CardColor getColor() {
        return color;
    }

    public void setColor(CardColor color) {
        this.color = color;
        this.imageUrl = generateImageUrl();
    }

    public String getValue() {
        return value;
    }

    public void setValue(String value) {
        this.value = value;
        this.imageUrl = generateImageUrl();
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public boolean isDiscarded() {
        return discarded;
    }

    public void setDiscarded(boolean discarded) {
        this.discarded = discarded;
    }

    public boolean isInDeck() {
        return inDeck;
    }

    public void setInDeck(boolean inDeck) {
        this.inDeck = inDeck;
    }

    public Long getGameId() {
        return gameId;
    }

    public void setGameId(Long gameId) {
        this.gameId = gameId;
    }

    // Helper methods
    private String generateImageUrl() {
        StringBuilder urlBuilder = new StringBuilder("/images/cards/");

        if (type == CardType.WILD || type == CardType.WILD_DRAW_FOUR) {
            urlBuilder.append("wild/");
            urlBuilder.append(type.name().toLowerCase());
            return urlBuilder.toString() + ".png";
        }

        urlBuilder.append(color.name().toLowerCase());
        urlBuilder.append("/");

        if (type == CardType.NUMBER) {
            urlBuilder.append(value);
        } else {
            urlBuilder.append(type.name().toLowerCase());
        }

        return urlBuilder.toString() + ".png";
    }

    /**
     * Determines if this card can be played on top of the given card.
     * @param topCard The top card on the discard pile
     * @return true if this card can be played, false otherwise
     */
    public boolean canPlayOn(Card topCard) {
        // Wild cards can always be played
        if (this.type == CardType.WILD || this.type == CardType.WILD_DRAW_FOUR) {
            return true;
        }

        // If the top card is wild and a color was chosen, check if this card matches that color
        if ((topCard.getType() == CardType.WILD || topCard.getType() == CardType.WILD_DRAW_FOUR)
                && topCard.getColor() != CardColor.WILD) {
            return this.color == topCard.getColor();
        }

        // Otherwise, the card can be played if it matches the color or type/value of the top card
        return this.color == topCard.getColor() ||
                (this.type == topCard.getType() && this.type != CardType.NUMBER) ||
                (this.type == CardType.NUMBER && topCard.getType() == CardType.NUMBER && this.value.equals(topCard.getValue()));
    }

    @Override
    public String toString() {
        if (type == CardType.NUMBER) {
            return color + " " + value;
        } else if (type == CardType.WILD || type == CardType.WILD_DRAW_FOUR) {
            return type.toString();
        } else {
            return color + " " + type;
        }
    }
}