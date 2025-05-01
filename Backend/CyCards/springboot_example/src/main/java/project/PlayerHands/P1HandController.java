package project.PlayerHands;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import project.card.CardColor;
import project.card.CardType;

import java.util.List;
import java.util.logging.Logger;


@RestController
@RequestMapping("/api/p1hand")
public class P1HandController {

    private static final Logger LOGGER = Logger.getLogger(P1HandController.class.getName());

    @Autowired
    private P1HandRepository p1HandRepository;

    @Autowired
    private P1HandService p1HandService;

    @PersistenceContext
    private EntityManager entityManager;

    // GET: Fetch all cards
    @GetMapping
    public List<Player1Card> getAllCards() {
        LOGGER.info("Fetching all cards");
        return p1HandRepository.findAll();
    }

    // GET: Fetch a card by ID
    @GetMapping("/{id}")
    public ResponseEntity<?> getCardById(@PathVariable Long id) {
        LOGGER.info("Fetching card with ID: " + id);
        Player1Card card = p1HandRepository.findById(id).orElse(null);
        if (card == null) {
            LOGGER.warning("Card with ID " + id + " not found");
            return ResponseEntity.badRequest().body("{\"message\":\"Card not found\"}");
        }
        return ResponseEntity.ok(card);
    }

    // POST: Create a new card
    @PostMapping
    public ResponseEntity<?> createCard(@RequestBody Player1Card card) {
        LOGGER.info("Creating new card: " + card);
        if (card == null || card.getType() == null || card.getValue() == null) {
            LOGGER.warning("Invalid card data");
            return ResponseEntity.badRequest().body("{\"message\":\"Invalid card data\"}");
        }
        Player1Card savedCard = p1HandRepository.save(card);
        LOGGER.info("Card created with ID: " + savedCard.getId());
        return ResponseEntity.ok("{\"message\":\"success\", \"id\":" + savedCard.getId() + "}");
    }

    // PUT: Update a card by ID
    @PutMapping("/{id}")
    public ResponseEntity<?> updateCard(@PathVariable Long id, @RequestBody Player1CardUpdateRequest updateRequest) {
        LOGGER.info("Updating card with ID: " + id);
        Player1Card existingCard = p1HandRepository.findById(id).orElse(null);
        if (existingCard == null) {
            LOGGER.warning("Card with ID " + id + " not found");
            return ResponseEntity.badRequest().body("{\"message\":\"Card not found\"}");
        }

        try {
            if (updateRequest.getType() != null && !updateRequest.getType().trim().isEmpty()) {
                existingCard.setType(CardType.valueOf(updateRequest.getType().toUpperCase()));

            }
            if (updateRequest.getColor() != null) {
                existingCard.setColor(CardColor.valueOf(updateRequest.getColor().toUpperCase()));
                ;
            }
            if (updateRequest.getValue() != null && !updateRequest.getValue().trim().isEmpty()) {
                existingCard.setValue(updateRequest.getValue());
            }
            p1HandRepository.save(existingCard);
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
        Player1Card card = p1HandRepository.findById(id).orElse(null);
        if (card == null) {
            LOGGER.warning("Card with ID " + id + " not found");
            return ResponseEntity.badRequest().body("{\"message\":\"Card not found\"}");
        }
        p1HandRepository.deleteById(id);
        LOGGER.info("Card with ID " + id + " deleted successfully");
        return ResponseEntity.ok("{\"message\":\"success\"}");
    }
}

// DTO for updating cards
class Player1CardUpdateRequest {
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
