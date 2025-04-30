package project.PlayerHands;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.util.List;
import java.util.logging.Logger;


@RestController
@RequestMapping("/api/hands")
public class HandsController {

    private static final Logger LOGGER = Logger.getLogger(HandsController.class.getName());

    @Autowired
    private HandsRepository handsRepository;

    @Autowired
    private HandsService handsService;

    @PersistenceContext
    private EntityManager entityManager;

    // GET: Fetch all cards
    @GetMapping
    public List<PlayerCard> getAllCards() {
        LOGGER.info("Fetching all cards");
        return handsRepository.findAll();
    }

    // GET: Fetch a card by ID
    @GetMapping("/{id}")
    public ResponseEntity<?> getCardById(@PathVariable Long id) {
        LOGGER.info("Fetching card with ID: " + id);
        PlayerCard card = handsRepository.findById(id).orElse(null);
        if (card == null) {
            LOGGER.warning("Card with ID " + id + " not found");
            return ResponseEntity.badRequest().body("{\"message\":\"Card not found\"}");
        }
        return ResponseEntity.ok(card);
    }

    // POST: Create a new card
    @PostMapping
    public ResponseEntity<?> createCard(@RequestBody PlayerCard card) {
        LOGGER.info("Creating new card: " + card);
        if (card == null || card.getType() == null || card.getValue() == null) {
            LOGGER.warning("Invalid card data");
            return ResponseEntity.badRequest().body("{\"message\":\"Invalid card data\"}");
        }
        PlayerCard savedCard = handsRepository.save(card);
        LOGGER.info("Card created with ID: " + savedCard.getId());
        return ResponseEntity.ok("{\"message\":\"success\", \"id\":" + savedCard.getId() + "}");
    }

    // PUT: Update a card by ID
    @PutMapping("/{id}")
    public ResponseEntity<?> updateCard(@PathVariable Long id, @RequestBody PlayerCardUpdateRequest updateRequest) {
        LOGGER.info("Updating card with ID: " + id);
        PlayerCard existingCard = handsRepository.findById(id).orElse(null);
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
            handsRepository.save(existingCard);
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
        PlayerCard card = handsRepository.findById(id).orElse(null);
        if (card == null) {
            LOGGER.warning("Card with ID " + id + " not found");
            return ResponseEntity.badRequest().body("{\"message\":\"Card not found\"}");
        }
        handsRepository.deleteById(id);
        LOGGER.info("Card with ID " + id + " deleted successfully");
        return ResponseEntity.ok("{\"message\":\"success\"}");
    }
}

// DTO for updating cards
class PlayerCardUpdateRequest {
    private String type;
    private String color;
    private String value;
    private String userNumber;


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

    public String UserNumber(){
        return userNumber;
    }

    public void UserNumber(String userNumber){
        this.userNumber = userNumber;
    }
}
