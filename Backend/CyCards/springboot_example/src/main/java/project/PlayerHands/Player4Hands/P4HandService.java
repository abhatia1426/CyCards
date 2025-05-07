package project.PlayerHands.Player4Hands;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Service
public class P4HandService {

    @Autowired
    private P4HandRepository p4HandRepository;
    // Define the colors, values, and special cards
    private static final String[] COLORS = {"RED", "YELLOW", "GREEN", "BLUE"};
    private static final String[] VALUES = {"0", "1", "2", "3", "4", "5", "6", "7", "8", "9", "SKIP", "REVERSE", "DRAW_TWO"};
    private static final String[] SPECIALS = {"WILD", "WILD_DRAW_FOUR"};

    private static final int CARDS_PER_PLAYER = 7;

    // Method to create and shuffle the deck
    private List<String> createAndShuffleDeck() {
        List<String> deck = new ArrayList<>();

        // Add colored cards (Each color has two of each 1-9 and action cards, but only one "0")
        for (String color : COLORS) {
            for (String value : VALUES) {
                deck.add(value + " " + color);
                if (!value.equals("0")) {  // 0 only appears once per color
                    deck.add(value + " " + color);
                }
            }
        }

        // Add 4 Wild and 4 Wild Draw Four cards (no color)
        for (String special : SPECIALS) {
            for (int i = 0; i < 4; i++) {
                deck.add(special);
            }
        }

        // Shuffle the deck
        Collections.shuffle(deck);
        return deck;
    }
}