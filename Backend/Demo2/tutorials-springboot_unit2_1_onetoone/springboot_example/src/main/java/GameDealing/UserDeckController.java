package GameDealing;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@RestController
@RequestMapping("/api/deck")
public class UserDeckController {
    private static final int REQUIRED_USERS = 4;
    private static final int CARDS_PER_USER = 7;
    private static final String[] COLORS = {"Red", "Blue", "Green", "Yellow"};
    private static final String[] VALUES = {"0", "1", "2", "3", "4", "5", "6", "7", "8", "9", "Skip", "Reverse", "Draw Two"};
    private static final String[] SPECIALS = {"Wild", "Wild Draw Four"};


    private final UserDeckRepository repository;

    public UserDeckController(UserDeckRepository repository) {
        this.repository = repository;
    }

    @PostMapping("/deal")
    public ResponseEntity<String> dealCards() {
        try {
            repository.deleteAll();
            List<String> deck = createAndShuffleDeck();
            int cardIndex = 0;
            for (int userNum = 1; userNum <= REQUIRED_USERS; userNum++) {
                List<String> userCards = new ArrayList<>();
                for (int i = 0; i < CARDS_PER_USER; i++) {
                    userCards.add(deck.get(cardIndex++));
                }
                UserDeck userDeck = new UserDeck(userNum, String.join(",", userCards));
                repository.save(userDeck);
            }
            return ResponseEntity.ok("Dealt 7 cards to each of 4 users");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PutMapping("/user/{userNumber}")
    public ResponseEntity<String> updateUserDeck(
            @PathVariable int userNumber,
            @RequestBody String newCards) {
        try {
            if (userNumber < 1 || userNumber > 4) {
                throw new IllegalArgumentException("User number must be 1-4");
            }
            String[] cardArray = newCards.split(",");
            if (cardArray.length != CARDS_PER_USER) {
                throw new IllegalArgumentException("Must provide exactly " + CARDS_PER_USER + " cards");
            }
            List<UserDeck> existingDecks = repository.findByUserNumber(userNumber);
            if (existingDecks.isEmpty()) {
                UserDeck newDeck = new UserDeck(userNumber, newCards);
                repository.save(newDeck);
            } else {
                UserDeck deck = existingDecks.get(0);
                deck.setCards(newCards);
                repository.save(deck);
            }
            return ResponseEntity.ok("Updated cards for user " + userNumber);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @DeleteMapping("/user/{userNumber}")
    public ResponseEntity<String> removeCheatingUser(@PathVariable int userNumber) {
        try {
            if (userNumber < 1 || userNumber > 4) {
                throw new IllegalArgumentException("User number must be 1-4");
            }
            repository.deleteByUserNumber(userNumber);
            return ResponseEntity.ok("User " + userNumber + " removed");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping("/user/{userNumber}")
    public ResponseEntity<List<UserDeck>> getUserCards(@PathVariable int userNumber) {
        List<UserDeck> userDecks = repository.findByUserNumber(userNumber);
        if (userDecks.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(userDecks);
    }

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

        Collections.shuffle(deck);
        return deck;
    }

}