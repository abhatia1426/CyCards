package project.Game;
import jakarta.persistence.*;

@Entity
@Inheritance(strategy = InheritanceType.TABLE_PER_CLASS)
@Table(name = "cards")
public class Card {

    @Id
    @GeneratedValue(strategy = GenerationType.TABLE)
    private Long id;

    private String type; // "NUMBER", "SPECIAL", "WILD"
    private String color; // "RED", "YELLOW", "GREEN", "BLUE", or null for Wild
    private String value; // "0"-"9", "SKIP", "REVERSE", "DRAW_TWO", "WILD", "WILD_DRAW_FOUR"

    public Card() {
    }

    public Card(String type, String color, String value) {
        this.type = type;
        this.color = color;
        this.value = value;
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
    }

    @Override
    public String toString() {
        return type + " " + (color != null ? color + " " : "") + value;
    }
}

