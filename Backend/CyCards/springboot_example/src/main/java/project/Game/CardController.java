package project.Game;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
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

    @PersistenceContext
    private EntityManager entityManager;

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
    @Transactional // Ensure transaction for delete and ALTER TABLE
    public ResponseEntity<?> createDeck(@RequestBody(required = false) Object ignoredBody) {
        LOGGER.info("Creating and saving new Uno deck");
        try {
            cardRepository.deleteAll(); // Clear existing cards
            LOGGER.info("Deleted all existing cards");

            // Reset AUTO_INCREMENT to 1
            entityManager.createNativeQuery("ALTER TABLE cards AUTO_INCREMENT = 1").executeUpdate();
            LOGGER.info("Reset AUTO_INCREMENT to 1");

            List<Card> deck = deckService.createDeck();
            LOGGER.info("Deck created with " + deck.size() + " cards");
            return ResponseEntity.ok("{\"message\":\"success\", \"deckSize\":" + deck.size() + "}");
        } catch (Exception e) {
            LOGGER.severe("Error creating deck: " + e.getMessage());
            return ResponseEntity.badRequest().body("{\"message\":\"Error: " + e.getMessage() + "\"}");
        }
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
            if (updateRequest.getType() != null && !updateRequest.getType().trim().isEmpty()) {
                existingCard.setType(updateRequest.getType());
            }
            if (updateRequest.getColor() != null) {
                existingCard.setColor(updateRequest.getColor());
            }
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

    // DELETE: Delete all cards in the table
    @DeleteMapping("/all")
    public ResponseEntity<?> deleteAllCards() {
        LOGGER.info("Received request to delete all cards");
        try {
            long cardCount = cardRepository.count();
            if (cardCount == 0) {
                LOGGER.info("No cards to delete");
                return ResponseEntity.ok("{\"message\":\"No cards to delete\"}");
            }
            cardRepository.deleteAll();
            LOGGER.info("Deleted all " + cardCount + " cards from the table");
            return ResponseEntity.ok("{\"message\":\"success\", \"deletedCount\":" + cardCount + "}");
        } catch (Exception e) {
            LOGGER.severe("Error deleting all cards: " + e.getMessage());
            return ResponseEntity.status(500).body("{\"message\":\"Error deleting cards: " + e.getMessage() + "\"}");
        }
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