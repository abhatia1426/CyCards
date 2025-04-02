package project.Game;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.logging.Logger;

@RestController
@RequestMapping("/api/cards")
@CrossOrigin(origins = "*")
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
    public ResponseEntity<List<Card>> getAllCards() {
        LOGGER.info("Fetching all cards");
        return ResponseEntity.ok(cardRepository.findAll());
    }

    // GET: Fetch a card by ID
    @GetMapping("/{id}")
    public ResponseEntity<?> getCardById(@PathVariable Long id) {
        LOGGER.info("Fetching card with ID: " + id);

        Optional<Card> cardOptional = cardRepository.findById(id);

        if (cardOptional.isEmpty()) {
            LOGGER.warning("Card with ID " + id + " not found");
            Map<String, String> error = new HashMap<>();
            error.put("error", "Card not found");
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
        }

        return ResponseEntity.ok(cardOptional.get());
    }

    // POST: Create a new card
    @PostMapping
    public ResponseEntity<?> createCard(@RequestBody Card card) {
        LOGGER.info("Creating new card: " + card);

        if (card == null || card.getType() == null || card.getValue() == null) {
            LOGGER.warning("Invalid card data");
            Map<String, String> error = new HashMap<>();
            error.put("error", "Invalid card data");
            return ResponseEntity.badRequest().body(error);
        }

        try {
            Card savedCard = cardRepository.save(card);
            LOGGER.info("Card created with ID: " + savedCard.getId());

            Map<String, Object> response = new HashMap<>();
            response.put("message", "Card created successfully");
            response.put("id", savedCard.getId());
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (Exception e) {
            LOGGER.severe("Error creating card: " + e.getMessage());
            Map<String, String> error = new HashMap<>();
            error.put("error", "Failed to create card: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    // POST: Initialize the standard deck in the database
    @PostMapping("/initialize")
    @Transactional
    public ResponseEntity<?> initializeDeck() {
        LOGGER.info("Initializing standard Uno deck in database");

        try {
            // Check if cards already exist
            long cardCount = cardRepository.count();

            if (cardCount > 0) {
                LOGGER.info("Cards already exist in database. Count: " + cardCount);
                Map<String, Object> response = new HashMap<>();
                response.put("message", "Cards already exist in database");
                response.put("count", cardCount);
                return ResponseEntity.ok(response);
            }

            // Create standard deck
            deckService.createStandardDeck();
            long newCount = cardRepository.count();

            LOGGER.info("Standard deck created with " + newCount + " cards");

            Map<String, Object> response = new HashMap<>();
            response.put("message", "Standard deck initialized successfully");
            response.put("cardCount", newCount);
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (Exception e) {
            LOGGER.severe("Error initializing deck: " + e.getMessage());
            Map<String, String> error = new HashMap<>();
            error.put("error", "Failed to initialize deck: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    // GET: Get a shuffled deck for a new game
    @GetMapping("/shuffled-deck")
    public ResponseEntity<?> getShuffledDeck() {
        LOGGER.info("Getting shuffled deck for new game");

        try {
            List<Card> shuffledDeck = deckService.createShuffledDeck();
            LOGGER.info("Created shuffled deck with " + shuffledDeck.size() + " cards");

            Map<String, Object> response = new HashMap<>();
            response.put("message", "Shuffled deck created successfully");
            response.put("deckSize", shuffledDeck.size());
            response.put("deck", shuffledDeck);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            LOGGER.severe("Error creating shuffled deck: " + e.getMessage());
            Map<String, String> error = new HashMap<>();
            error.put("error", "Failed to create shuffled deck: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    // PUT: Update a card by ID
    @PutMapping("/{id}")
    public ResponseEntity<?> updateCard(@PathVariable Long id, @RequestBody Card updatedCard) {
        LOGGER.info("Updating card with ID: " + id);

        Optional<Card> existingCardOptional = cardRepository.findById(id);

        if (existingCardOptional.isEmpty()) {
            LOGGER.warning("Card with ID " + id + " not found for update");
            Map<String, String> error = new HashMap<>();
            error.put("error", "Card not found");
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
        }

        try {
            Card existingCard = existingCardOptional.get();

            // Update fields if provided
            if (updatedCard.getType() != null) {
                existingCard.setType(updatedCard.getType());
            }

            if (updatedCard.getColor() != null) {
                existingCard.setColor(updatedCard.getColor());
            }

            if (updatedCard.getValue() != null) {
                existingCard.setValue(updatedCard.getValue());
            }

            if (updatedCard.getActiveColor() != null) {
                existingCard.setActiveColor(updatedCard.getActiveColor());
            }

            Card savedCard = cardRepository.save(existingCard);
            LOGGER.info("Card with ID " + id + " updated successfully");

            Map<String, String> response = new HashMap<>();
            response.put("message", "Card updated successfully");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            LOGGER.severe("Error updating card: " + e.getMessage());
            Map<String, String> error = new HashMap<>();
            error.put("error", "Failed to update card: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    // DELETE: Delete a card by ID
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteCard(@PathVariable Long id) {
        LOGGER.info("Deleting card with ID: " + id);

        if (!cardRepository.existsById(id)) {
            LOGGER.warning("Card with ID " + id + " not found for deletion");
            Map<String, String> error = new HashMap<>();
            error.put("error", "Card not found");
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
        }

        try {
            cardRepository.deleteById(id);
            LOGGER.info("Card with ID " + id + " deleted successfully");

            Map<String, String> response = new HashMap<>();
            response.put("message", "Card deleted successfully");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            LOGGER.severe("Error deleting card: " + e.getMessage());
            Map<String, String> error = new HashMap<>();
            error.put("error", "Failed to delete card: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    // DELETE: Reset the card database
    @DeleteMapping("/reset")
    @Transactional
    public ResponseEntity<?> resetCardDatabase() {
        LOGGER.info("Resetting card database");

        try {
            long cardCount = cardRepository.count();
            cardRepository.deleteAll();

            // Reset auto-increment if needed
            if (cardCount > 0) {
                try {
                    entityManager.createNativeQuery("ALTER TABLE cards AUTO_INCREMENT = 1").executeUpdate();
                    LOGGER.info("Reset AUTO_INCREMENT to 1");
                } catch (Exception e) {
                    LOGGER.warning("Failed to reset AUTO_INCREMENT: " + e.getMessage() + " (This may be expected for some database types)");
                }
            }

            LOGGER.info("Deleted all " + cardCount + " cards from the database");

            // Recreate standard deck
            deckService.createStandardDeck();
            long newCount = cardRepository.count();

            LOGGER.info("Reset complete. New card count: " + newCount);

            Map<String, Object> response = new HashMap<>();
            response.put("message", "Card database reset successfully");
            response.put("deletedCount", cardCount);
            response.put("newCount", newCount);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            LOGGER.severe("Error resetting card database: " + e.getMessage());
            Map<String, String> error = new HashMap<>();
            error.put("error", "Failed to reset card database: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }
}