package project.PlayerHands;
import jakarta.persistence.*;

import project.card.Card;

import project.Game.PlayerCard;


@Entity
@Table(name = "p2hand")
public class Player2Card extends PlayerCard {

    @Id
    @GeneratedValue(strategy = GenerationType.TABLE)
    private Long id;


//    @ManyToOne
//    @JoinColumn(name = "player_id")
//    private Player player; // Players 1-4

    public Player2Card() {
    }
}

