package project.DiscardPileCard;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.logging.Logger;

@RestController
@RequestMapping("/api/discardpilecard")
public class DiscardPileController {

    private static final Logger LOGGER = Logger.getLogger(DiscardPileController.class.getName());

    @Autowired
    private DiscardPileRepository discardPileRepository;

    @Autowired
    private DiscardPileService discardPileService;

    // GET: all cards in discard pile
    @GetMapping
    public List<DiscardPile> getAllCards() {
        LOGGER.info("Fetching all cards in discard pile");
        return discardPileRepository.findAll();
    }

    // GET: top of discard pile (last added)
    @GetMapping("/top")
    public ResponseEntity<?> getTopCard() {
        List<DiscardPile> cards = discardPileRepository.findAll();
        if (cards.isEmpty()) {
            return ResponseEntity.badRequest().body("{\"message\":\"Discard pile is empty\"}");
        }
        return ResponseEntity.ok(cards.get(cards.size() - 1));
    }

    // POST: Add a card to the pile
    @PostMapping
    public ResponseEntity<?> addCard(@RequestBody DiscardPile card) {
        if (card == null || card.getValue() == null || card.getType() == null) {
            return ResponseEntity.badRequest().body("{\"message\":\"Invalid card data\"}");
        }
        DiscardPile saved = discardPileRepository.save(card);
        LOGGER.info("Card added to discard pile with ID: " + saved.getId());
        return ResponseEntity.ok("{\"message\":\"success\", \"id\":" + saved.getId() + "}");
    }

    // PUT: Update a card
    @PutMapping("/{id}")
    public ResponseEntity<?> updateCard(@PathVariable Long id, @RequestBody DiscardPileCardUpdateRequest updateRequest) {
        DiscardPile card = discardPileRepository.findById(id).orElse(null);
        if (card == null) {
            return ResponseEntity.badRequest().body("{\"message\":\"Card not found\"}");
        }

        if (updateRequest.getType() != null && !updateRequest.getType().isEmpty()) {
            card.setType(updateRequest.getType());
        }
        if (updateRequest.getColor() != null) {
            card.setColor(updateRequest.getColor());
        }
        if (updateRequest.getValue() != null && !updateRequest.getValue().isEmpty()) {
            card.setValue(updateRequest.getValue());
        }

        discardPileRepository.save(card);
        return ResponseEntity.ok("{\"message\":\"success\"}");
    }

    // DELETE: Remove a card
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteCard(@PathVariable Long id) {
        DiscardPile card = discardPileRepository.findById(id).orElse(null);
        if (card == null) {
            return ResponseEntity.badRequest().body("{\"message\":\"Card not found\"}");
        }
        discardPileRepository.delete(card);
        return ResponseEntity.ok("{\"message\":\"success\"}");
    }
}
 class DiscardPileCardUpdateRequest {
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

