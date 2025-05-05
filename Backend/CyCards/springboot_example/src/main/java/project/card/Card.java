package project.card;

import jakarta.persistence.*;
import com.fasterxml.jackson.annotation.JsonIgnore;
import project.user.User;
import com.fasterxml.jackson.annotation.JsonBackReference;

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
    private String value;

    @Column(name = "image_url")
    private String imageUrl;

    @Column(name = "is_discarded")
    private boolean discarded = false;

    @Column(name = "is_in_deck")
    private boolean inDeck = true;

    @JsonIgnore
    @Column(name = "game_id")
    private Long gameId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "player_id")
    @JsonBackReference
    private User playerHoldingCard;

    public Card() {
    }

    public Card(CardColor color, CardType type, String value) {
        this.color = color;
        this.type = type;
        this.value = value;
        this.discarded = false;
        this.inDeck = true;
        this.imageUrl = generateImageUrl();
    }

    public Card(CardColor color, CardType type) {
        this.color = color;
        this.type = type;
        this.value = null;
        this.discarded = false;
        this.inDeck = true;
        this.imageUrl = generateImageUrl();
    }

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

    public User getPlayerHoldingCard() {
        return playerHoldingCard;
    }

    public void setPlayerHoldingCard(User playerHoldingCard) {
        this.playerHoldingCard = playerHoldingCard;
    }

    private String generateImageUrl() {
        StringBuilder urlBuilder = new StringBuilder("/images/cards/");

        if (type == CardType.WILD || type == CardType.WILD_DRAW_FOUR) {
            // Ensure WILD cards have a consistent base image path even if color changes later
            urlBuilder.append("wild/");
            urlBuilder.append(type.name().toLowerCase());
            // If color is set (e.g. after playing a wild), don't change the base image URL
            // The actual displayed color choice is managed by game state, not the image URL itself.
        } else if (this.color != null) {
            urlBuilder.append(this.color.name().toLowerCase());
            urlBuilder.append("/");

            if (type == CardType.NUMBER) {
                urlBuilder.append(value);
            } else {
                urlBuilder.append(type.name().toLowerCase());
            }
        } else {
            // Fallback or placeholder if color is somehow null for a non-wild card
            // This shouldn't happen with proper creation logic
            urlBuilder.append("unknown");
        }


        return urlBuilder.toString() + ".png";
    }

    public boolean canPlayOn(Card topCard) {
        if (this.type == CardType.WILD || this.type == CardType.WILD_DRAW_FOUR) {
            return true;
        }

        // Handle the case where the top card was a Wild card and a color was chosen
        if ((topCard.getType() == CardType.WILD || topCard.getType() == CardType.WILD_DRAW_FOUR)
                && topCard.getColor() != CardColor.WILD && topCard.getColor() != null ) {
            return this.color == topCard.getColor();
        }

        // Standard play rules: Match color OR match type/value
        return this.color == topCard.getColor() ||
                (this.type == topCard.getType() && this.type != CardType.NUMBER) || // Match action cards
                (this.type == CardType.NUMBER && topCard.getType() == CardType.NUMBER && this.value != null && this.value.equals(topCard.getValue())); // Match number cards
    }


    @Override
    public String toString() {
        if (type == CardType.NUMBER) {
            return (color != null ? color : "") + " " + value;
        } else if (type == CardType.WILD || type == CardType.WILD_DRAW_FOUR) {
            return type.toString() + (color != null && color != CardColor.WILD ? " (" + color + ")" : ""); // Show chosen color if set
        } else {
            return (color != null ? color : "") + " " + type;
        }
    }
}