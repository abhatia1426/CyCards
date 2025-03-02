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

    // Generate a standard Uno deck and save to database
    public List<Card> createDeck() {
        List<Card> deck = new ArrayList<>();

        // Colors
        String[] colors = {"RED", "YELLOW", "GREEN", "BLUE"};

        // Number cards: 0-9 per color (1 zero, 2 of each 1-9)
        for (String color : colors) {
            // Zero card (1 per color)
            deck.add(new Card("NUMBER", color, "0"));
            // 1-9 cards (2 per number per color)
            for (int num = 1; num <= 9; num++) {
                deck.add(new Card("NUMBER", color, String.valueOf(num)));
                deck.add(new Card("NUMBER", color, String.valueOf(num)));
            }
        }

        // Special cards: Skip, Reverse, Draw Two (2 per color)
        for (String color : colors) {
            // Skip
            deck.add(new Card("SPECIAL", color, "SKIP"));
            deck.add(new Card("SPECIAL", color, "SKIP"));
            // Reverse
            deck.add(new Card("SPECIAL", color, "REVERSE"));
            deck.add(new Card("SPECIAL", color, "REVERSE"));
            // Draw Two
            deck.add(new Card("SPECIAL", color, "DRAW_TWO"));
            deck.add(new Card("SPECIAL", color, "DRAW_TWO"));
        }

        // Wild cards: Wild, Wild Draw Four (4 each)
        for (int i = 0; i < 4; i++) {
            deck.add(new Card("WILD", null, "WILD"));
            deck.add(new Card("WILD", null, "WILD_DRAW_FOUR"));
        }

        // Save all cards to database
        deck = cardRepository.saveAll(deck);

        // Shuffle the deck
        Collections.shuffle(deck);
        return deck;
    }

    // Draw a card from the deck (in memory for simplicity, or delete from DB if needed)
    public Card drawCard(List<Card> deck) {
        if (deck.isEmpty()) {
            // Handle empty deck (e.g., reshuffle discard pile, for now return null)
            return null;
        }
        return deck.remove(0);
    }

    // Deal initial cards to players (7 cards each)
    public List<Card> dealCards(List<Card> deck, int numberOfCards) {
        List<Card> hand = new ArrayList<>();
        for (int i = 0; i < numberOfCards && !deck.isEmpty(); i++) {
            hand.add(drawCard(deck));
        }
        return hand;
    }
}