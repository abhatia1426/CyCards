package project.PlayerHands;
import jakarta.persistence.*;


@Entity
@Table(name = "hands")
public class PlayerCard {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String type; // "NUMBER", "SPECIAL", "WILD"
    private String color; // "RED", "YELLOW", "GREEN", "BLUE", or null for Wild
    private String value; // "0"-"9", "SKIP", "REVERSE", "DRAW_TWO", "WILD", "WILD_DRAW_FOUR"

//    @ManyToOne
//    @JoinColumn(name = "player_id")
//    private Player player; // Players 1-4

    public PlayerCard() {
    }

    public PlayerCard(String type, String color, String value, String userNumber) {
        this.type = type;
        this.color = color;
        this.value = value;
//        this.player = player;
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

//    public Player getPlayer() { return player; }
//
//    public void setPlayer(Player player) { this.player = player; }

    @Override
    public String toString() {
        return type + " " + (color != null ? color + " " : "") + value;
    }
}

