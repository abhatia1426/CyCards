package project.DiscardPile;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "discard_pile")
public class DiscardPile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "game_id", nullable = false)
    private long gameId;

    @ElementCollection
    @CollectionTable(name = "discard_pile_cards", joinColumns = @JoinColumn(name = "discard_pile_id"))
    @Column(name = "card")
    private List<String> cards = new ArrayList<>();

    @Column(name = "last_updated")
    private LocalDateTime lastUpdated;

    @Column(name = "total_cards")
    private int totalCards;

    public DiscardPile() {

    }

    public DiscardPile(Long gameId){
        this.gameId = gameId;
        this.lastUpdated = LocalDateTime.now();
        this.totalCards = 0;
    }


    public long getId(){
        return id;
    }


    public void setId(Long id){
        this.id = id;
    }

    public Long getGameId() {
        return gameId;
    }

    public void setGameId(Long gameId) {
        this.gameId = gameId;
    }

    public List<String> getCards() {
        return cards;
    }

    public void setCards(List<String> cards){
        this.cards = cards;
        this.totalCards = cards.size();
        this.lastUpdated = LocalDateTime.now();
    }

    public LocalDateTime getLastUpdated() {
        return lastUpdated;
    }

    public void setLastUpdated(LocalDateTime lastUpdated) {
        this.lastUpdated = lastUpdated;
    }

    public int getTotalCards() {
        return totalCards;
    }

    public void setTotalCards(int totalCards) {
        this.totalCards = totalCards;
    }

    public void addCard(String card) {
        this.cards.add(card);
        this.totalCards = this.cards.size();
        this.lastUpdated = LocalDateTime.now();
    }

    public String removeTopCard(){
        if(!cards.isEmpty()){
            String card = cards.remove(cards.size() - 1);
            this.totalCards = this.cards.size();
            this.lastUpdated = LocalDateTime.now();
            return card;
        }
        return null;
    }

    public String getTopCard(){
        if(!cards.isEmpty()){
            return cards.get(cards.size() - 1);
        }
        return null;
    }
}