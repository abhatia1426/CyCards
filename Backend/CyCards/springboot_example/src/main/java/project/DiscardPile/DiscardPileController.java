package project.DiscardPile;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;


import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/discard-piles")
public class DiscardPileController {

    @Autowired
    private DiscardPileRepository discardPileRepository;

    // Create a new discard pile for a game
    @PostMapping("/game/{gameId}")
    public ResponseEntity<DiscardPile> createDiscardPile(@PathVariable Long gameId) {
        DiscardPile discardPile = new DiscardPile(gameId);
        DiscardPile savedPile = discardPileRepository.save(discardPile);
        return ResponseEntity.ok(savedPile);
    }

    // Get all discard piles for a game
    @GetMapping("/game/{gameId}")
    public ResponseEntity<List<DiscardPile>> getDiscardPileByGame(@PathVariable Long gameId) {
        List<DiscardPile> piles = discardPileRepository.findByGameId(gameId);
        return ResponseEntity.ok(piles);
    }

    // Get a specific discard pile
    @GetMapping("/{id}")
    public ResponseEntity<DiscardPile> getDiscardPile(@PathVariable Long id) {
        Optional<DiscardPile> discardPile = discardPileRepository.findById(id);
        return discardPile.map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    // Add a card to the discard pile
    @PostMapping("/{id}/add-card")
    public ResponseEntity<DiscardPile> addCard(@PathVariable Long id, @RequestBody String card) {
        Optional<DiscardPile> optionalPile = discardPileRepository.findById(id);
        if (optionalPile.isPresent()) {
            DiscardPile discardPile = optionalPile.get();
            discardPile.addCard(card);
            DiscardPile updatedPile = discardPileRepository.save(discardPile);
            return ResponseEntity.ok(updatedPile);
        }
        return ResponseEntity.notFound().build();
    }

    // Remove top card from discard pile
    @PostMapping("/{id}/remove-top")
    public ResponseEntity<String> removeTopCard(@PathVariable Long id) {
        Optional<DiscardPile> optionalPile = discardPileRepository.findById(id);
        if (optionalPile.isPresent()) {
            DiscardPile discardPile = optionalPile.get();
            String card = discardPile.removeTopCard();
            discardPileRepository.save(discardPile);
            return card != null ? ResponseEntity.ok(card) : ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }

    // Get top card without removing it
    @GetMapping("/{id}/top-card")
    public ResponseEntity<String> getTopCard(@PathVariable Long id) {
        Optional<DiscardPile> optionalPile = discardPileRepository.findById(id);
        if (optionalPile.isPresent()) {
            String card = optionalPile.get().getTopCard();
            return card != null ? ResponseEntity.ok(card) : ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }
}
