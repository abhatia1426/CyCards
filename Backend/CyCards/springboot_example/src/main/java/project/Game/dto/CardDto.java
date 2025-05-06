package project.Game.dto; // Or your chosen DTO package

import project.card.Card;
import project.card.CardColor;
import project.card.CardType;

public class CardDto {
    private Long id;
    private CardType type;
    private CardColor color; // Represents the "active" color (chosen color for wilds)
    private String value;
    private String imageUrl;

    public CardDto(Card card, CardColor activeColor) {
        this.id = card.getId();
        this.type = card.getType();
        this.value = card.getValue();
        this.imageUrl = card.getImageUrl();

        // If the card is a wild card and an active color is specified (chosen color), use that.
        // Otherwise, use the card's inherent color.
        if ((card.getType() == CardType.WILD || card.getType() == CardType.WILD_DRAW_FOUR) && activeColor != null) {
            this.color = activeColor;
        } else {
            this.color = card.getColor();
        }
    }

    public CardDto(Card card) { // Simpler constructor if active color isn't relevant for this context
        this(card, card.getColor()); // Defaults to card's own color
        if (card.getType() == CardType.WILD || card.getType() == CardType.WILD_DRAW_FOUR) {
            // For wild cards not yet played or whose chosen color isn't yet set for the DTO context,
            // their inherent color is WILD. Client might need to know this.
            this.color = CardColor.WILD;
        }
    }


    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public CardType getType() { return type; }
    public void setType(CardType type) { this.type = type; }
    public CardColor getColor() { return color; }
    public void setColor(CardColor color) { this.color = color; }
    public String getValue() { return value; }
    public void setValue(String value) { this.value = value; }
    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }
}