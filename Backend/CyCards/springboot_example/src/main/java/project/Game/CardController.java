package project.Game;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.logging.Logger;

@RestController
@RequestMapping("/api/cards")
public class CardController {

    private static final Logger LOGGER = Logger.getLogger(CardController.class.getName());

    @Autowired
    private CardRepository cardRepository;

    @Autowired
    private DeckService deckService;

    // GET: Fetch all cards
    @GetMapping
    public List<Card> getAllCards() {
        LOGGER.info("Fetching all cards");
        return cardRepository.findAll();
    }

    // GET: Fetch a card by ID
    @GetMapping("/{id}")
    public ResponseEntity<?> getCardById(@PathVariable Long id) {
        LOGGER.info("Fetching card with ID: " + id);
        Card card = cardRepository.findById(id).orElse(null);
        if (card == null) {
            LOGGER.warning("Card with ID " + id + " not found");
            return ResponseEntity.badRequest().body("{\"message\":\"Card not found\"}");
        }
        return ResponseEntity.ok(card);
    }

    // POST: Create a new card
    @PostMapping
    public ResponseEntity<?> createCard(@RequestBody Card card) {
        LOGGER.info("Creating new card: " + card);
        if (card == null || card.getType() == null || card.getValue() == null) {
            LOGGER.warning("Invalid card data");
            return ResponseEntity.badRequest().body("{\"message\":\"Invalid card data\"}");
        }
        Card savedCard = cardRepository.save(card);
        LOGGER.info("Card created with ID: " + savedCard.getId());
        return ResponseEntity.ok("{\"message\":\"success\", \"id\":" + savedCard.getId() + "}");
    }

    // POST: Create a new deck and save all cards to the database
    @PostMapping("/create-deck")
    public ResponseEntity<?> createDeck() {
        LOGGER.info("Creating and saving new Uno deck");
        List<Card> deck = deckService.createDeck();
        LOGGER.info("Deck created with " + deck.size() + " cards");
        return ResponseEntity.ok("{\"message\":\"success\", \"deckSize\":" + deck.size() + "}");
    }

    // PUT: Update a card by ID
    @PutMapping("/{id}")
    public ResponseEntity<?> updateCard(@PathVariable Long id, @RequestBody CardUpdateRequest updateRequest) {
        LOGGER.info("Updating card with ID: " + id);
        Card existingCard = cardRepository.findById(id).orElse(null);
        if (existingCard == null) {
            LOGGER.warning("Card with ID " + id + " not found");
            return ResponseEntity.badRequest().body("{\"message\":\"Card not found\"}");
        }

        try {
            // Update type if provided
            if (updateRequest.getType() != null && !updateRequest.getType().trim().isEmpty()) {
                existingCard.setType(updateRequest.getType());
            }

            // Update color if provided
            if (updateRequest.getColor() != null) {
                existingCard.setColor(updateRequest.getColor());
            }

            // Update value if provided
            if (updateRequest.getValue() != null && !updateRequest.getValue().trim().isEmpty()) {
                existingCard.setValue(updateRequest.getValue());
            }

            cardRepository.save(existingCard);
            LOGGER.info("Card with ID " + id + " updated successfully");
            return ResponseEntity.ok("{\"message\":\"success\"}");
        } catch (Exception e) {
            LOGGER.severe("Error updating card with ID " + id + ": " + e.getMessage());
            throw e;
        }
    }

    // DELETE: Delete a card by ID
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteCard(@PathVariable Long id) {
        LOGGER.info("Deleting card with ID: " + id);
        Card card = cardRepository.findById(id).orElse(null);
        if (card == null) {
            LOGGER.warning("Card with ID " + id + " not found");
            return ResponseEntity.badRequest().body("{\"message\":\"Card not found\"}");
        }
        cardRepository.deleteById(id);
        LOGGER.info("Card with ID " + id + " deleted successfully");
        return ResponseEntity.ok("{\"message\":\"success\"}");
    }
}

// DTO for updating cards
class CardUpdateRequest {
    private String type;
    private String color;
    private String value;

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getColor() {
        return color;
    }

    public void setColor(String color) {
        this.color = color;
    }

    public String getValue() {
        return value;
    }

    public void setValue(String value) {
        this.value = value;
    }
}