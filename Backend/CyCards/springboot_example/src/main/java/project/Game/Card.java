package project.Game;

import jakarta.persistence.*;
import com.fasterxml.jackson.annotation.JsonIgnore;

@Entity
@Table(name = "cards")
public class Card {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String type; // "NUMBER", "SPECIAL", "WILD"

    private String color; // "RED", "YELLOW", "GREEN", "BLUE", null for Wild cards

    @Column(nullable = false)
    private String value; // "0"-"9", "SKIP", "REVERSE", "DRAW_TWO", "WILD", "WILD_DRAW_FOUR"

    // For wild cards, stores the chosen color after play
    private String activeColor;

    @Column(nullable = false)
    private Integer pointValue;

    // Card state properties
    private boolean inDeck;
    private boolean inDiscard;

    public Card() {
        this.inDeck = true;
        this.inDiscard = false;
    }

    public Card(String type, String color, String value) {
        this();
        this.type = type;
        this.color = color;
        this.value = value;
        this.pointValue = calculatePointValue();
    }

    public Card(String type, String color, String value, boolean inDeck) {
        this(type, color, value);
        this.inDeck = inDeck;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
        // Update point value if type changes
        this.pointValue = calculatePointValue();
    }

    public String getColor() {
        return color;
    }

    public void setColor(String color) {
        this.color = color;
    }

    public String getValue() {
        return value;
    }

    public void setValue(String value) {
        this.value = value;
        // Update point value if value changes
        this.pointValue = calculatePointValue();
    }

    public String getActiveColor() {
        // For non-wild cards, active color is the card's color
        if (activeColor == null && !"WILD".equals(type)) {
            return color;
        }
        return activeColor;
    }

    public void setActiveColor(String activeColor) {
        this.activeColor = activeColor;
    }

    public Integer getPointValue() {
        return pointValue;
    }

    public void setPointValue(Integer pointValue) {
        this.pointValue = pointValue;
    }

    public boolean isInDeck() {
        return inDeck;
    }

    public void setInDeck(boolean inDeck) {
        this.inDeck = inDeck;
    }

    public boolean isInDiscard() {
        return inDiscard;
    }

    public void setInDiscard(boolean inDiscard) {
        this.inDiscard = inDiscard;
    }

    // Helper methods

    /**
     * Calculate the point value based on card type and value
     */
    @JsonIgnore
    private Integer calculatePointValue() {
        if ("NUMBER".equals(type)) {
            try {
                return Integer.parseInt(value);
            } catch (NumberFormatException e) {
                return 0;
            }
        } else if ("SPECIAL".equals(type)) {
            return 20; // SKIP, REVERSE, DRAW_TWO are worth 20 points
        } else if ("WILD".equals(type)) {
            return 50; // WILD and WILD_DRAW_FOUR are worth 50 points
        }
        return 0;
    }

    /**
     * Check if this card can be played on top of the given card
     */
    @JsonIgnore
    public boolean canPlayOn(Card topCard) {
        if (topCard == null) {
            return true; // First card can be anything
        }

        // Wild cards can always be played
        if ("WILD".equals(type)) {
            return true;
        }

        // Match by color
        if (color != null && color.equals(topCard.getActiveColor())) {
            return true;
        }

        // Match by value
        if (value != null && value.equals(topCard.getValue())) {
            return true;
        }

        return false;
    }

    /**
     * Get a display name for the card
     */
    @JsonIgnore
    public String getDisplayName() {
        if ("WILD".equals(type)) {
            if ("WILD_DRAW_FOUR".equals(value)) {
                return "Wild Draw Four";
            }
            return "Wild";
        }

        String colorDisplay = (color != null) ? color.substring(0, 1) + color.substring(1).toLowerCase() : "";

        if ("NUMBER".equals(type)) {
            return colorDisplay + " " + value;
        } else {
            if ("SKIP".equals(value)) {
                return colorDisplay + " Skip";
            } else if ("REVERSE".equals(value)) {
                return colorDisplay + " Reverse";
            } else if ("DRAW_TWO".equals(value)) {
                return colorDisplay + " Draw Two";
            }
        }

        return toString();
    }

    @Override
    public String toString() {
        return "Card{" +
                "id=" + id +
                ", type='" + type + '\'' +
                ", color='" + color + '\'' +
                ", value='" + value + '\'' +
                ", activeColor='" + activeColor + '\'' +
                ", points=" + pointValue +
                '}';
    }
}