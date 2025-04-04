package project.PlayerHands;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;


@Entity
@Table(name = "hands")
public class PlayerCard {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String type; // "NUMBER", "SPECIAL", "WILD"
    private String color; // "RED", "YELLOW", "GREEN", "BLUE", or null for Wild
    private String value; // "0"-"9", "SKIP", "REVERSE", "DRAW_TWO", "WILD", "WILD_DRAW_FOUR"
    private String userNumber; // "1"-"4"

    public PlayerCard() {
    }

    public PlayerCard(String type, String color, String value, String userNumber) {
        this.type = type;
        this.color = color;
        this.value = value;
        this.userNumber = userNumber;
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

    public String getUserNumber() {return userNumber;}

    public void setUserNumber(String userNumber) {this.userNumber = userNumber;}

    @Override
    public String toString() {
        return type + " " + (color != null ? color + " " : "") + value;
    }
}

