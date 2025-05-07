package project.PlayerHands.Player4Hands;
import jakarta.persistence.*;

import project.Game.PlayerCard;


@Entity
@Table(name = "p4hand")
public class Player4Card extends PlayerCard {

    @Id
    @GeneratedValue(strategy = GenerationType.TABLE)
    private Long id;


//    @ManyToOne
//    @JoinColumn(name = "player_id")
//    private Player player; // Players 1-4

    public Player4Card() {
    }
}

