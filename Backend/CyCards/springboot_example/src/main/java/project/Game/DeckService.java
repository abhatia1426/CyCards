package project.Game;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import project.card.Card;
import project.card.CardColor;
import project.card.CardType;
import project.card.CardRepository;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Service
public class DeckService {

    @Autowired
    private CardRepository cardRepository;

    public List<Card> createDeck() {
        List<Card> deck = new ArrayList<>();

        CardColor[] colors = {CardColor.RED, CardColor.YELLOW, CardColor.GREEN, CardColor.BLUE};

        // Number cards: One 0 per color, two 1-9 per color
        for (CardColor color : colors) {
            // One 0
            deck.add(new Card(color, CardType.NUMBER, "0"));
            // Two of each 1-9
            for (int num = 1; num <= 9; num++) {
                String value = String.valueOf(num);
                deck.add(new Card(color, CardType.NUMBER, value));
                deck.add(new Card(color, CardType.NUMBER, value));
            }
        }

        // Action cards: Two of each (Skip, Reverse, Draw Two) per color
        CardType[] actions = {CardType.SKIP, CardType.REVERSE, CardType.DRAW_TWO};
        for (CardColor color : colors) {
            for (CardType action : actions) {
                deck.add(new Card(color, action));  // uses the (color, type) constructor
                deck.add(new Card(color, action));
            }
        }

        // Wild cards: Four Wild, Four Wild Draw Four
        for (int i = 0; i < 4; i++) {
            deck.add(new Card(null, CardType.WILD));            // uses (color, type) constructor
            deck.add(new Card(null, CardType.WILD_DRAW_FOUR));
        }

        // Shuffle the deck
        Collections.shuffle(deck);

        // Save to database
        deck.forEach(cardRepository::save);

        return deck;
    }
}
