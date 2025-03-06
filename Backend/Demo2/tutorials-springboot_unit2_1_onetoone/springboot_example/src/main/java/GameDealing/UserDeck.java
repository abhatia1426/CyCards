package GameDealing;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "user_deck")
public class UserDeck {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private int userNumber; // 1, 2, 3, or 4
    private String cards;   // Comma-separated list of cards (e.g., "Ace of Spades,2 of Hearts,...")

    public UserDeck() {}
    public UserDeck(int userNumber, String cards) {
        this.userNumber = userNumber;
        this.cards = cards;
    }

    // Getters and setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public int getUserNumber() { return userNumber; }
    public void setUserNumber(int userNumber) { this.userNumber = userNumber; }
    public String getCards() { return cards; }
    public void setCards(String cards) { this.cards = cards; }
}