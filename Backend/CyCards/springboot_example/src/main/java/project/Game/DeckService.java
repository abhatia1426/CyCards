package project.Game;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;


@Service
public class DeckService {

    @Autowired
    private CardRepository cardRepository;

    public List<Card> createDeck() {
        List<Card> deck = new ArrayList<>();

        String[] colors = {"RED", "YELLOW", "GREEN", "BLUE"};

        // Number cards: One 0 per color, two 1-9 per color
        for (String color : colors) {
            // One 0
            deck.add(new Card("NUMBER", color, "0"));
            // Two of each 1-9
            for (int num = 1; num <= 9; num++) {
                deck.add(new Card("NUMBER", color, String.valueOf(num)));
                deck.add(new Card("NUMBER", color, String.valueOf(num)));
            }
        }

        // Action cards: Two of each (Skip, Reverse, Draw Two) per color
        String[] actions = {"SKIP", "REVERSE", "DRAW_TWO"};
        for (String color : colors) {
            for (String action : actions) {
                deck.add(new Card("SPECIAL", color, action));
                deck.add(new Card("SPECIAL", color, action));
            }
        }

        // Wild cards: Four Wild, Four Wild Draw Four
        for (int i = 0; i < 4; i++) {
            deck.add(new Card("WILD", null, "WILD"));
            deck.add(new Card("WILD", null, "WILD_DRAW_FOUR"));
        }

        // Shuffle the deck
        Collections.shuffle(deck);

        // Save to database (optional, depending on your flow)
        deck.forEach(cardRepository::save);

        return deck;
    }
}
