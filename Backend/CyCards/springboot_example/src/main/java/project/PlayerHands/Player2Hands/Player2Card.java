package project.PlayerHands.Player2Hands;
import jakarta.persistence.*;

import project.Game.PlayerCard;


@Entity
@Table(name = "p2hand")
public class Player2Card extends PlayerCard {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;


//    @ManyToOne
//    @JoinColumn(name = "player_id")
//    private Player player; // Players 1-4

    public Player2Card() {
    }
}

