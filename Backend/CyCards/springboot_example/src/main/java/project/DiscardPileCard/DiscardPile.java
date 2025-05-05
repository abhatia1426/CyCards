package project.DiscardPileCard;

import jakarta.persistence.*;
import project.Game.PlayerCard;

@Entity
@Table(name = "discard_pile")
public class DiscardPile extends PlayerCard {

    @Id
    @GeneratedValue(strategy = GenerationType.TABLE)
    private Long id;

    public DiscardPile() {
    }

    public Long getId() {
        return id;
    }
}
