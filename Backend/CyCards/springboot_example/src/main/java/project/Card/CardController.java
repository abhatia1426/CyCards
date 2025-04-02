package project.Card;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/cards")
public class CardController {

    private final CardRepository cardRepository;

    @Autowired
    public CardController(CardRepository cardRepository) {
        this.cardRepository = cardRepository;
    }

    @GetMapping("/game/{gameId}")
    public ResponseEntity<List<Card>> getCardsByGameId(@PathVariable Long gameId) {
        List<Card> cards = cardRepository.findByGameId(gameId);
        return ResponseEntity.ok(cards);
    }

    @GetMapping("/game/{gameId}/discard")
    public ResponseEntity<List<Card>> getDiscardPile(@PathVariable Long gameId) {
        List<Card> discardPile = cardRepository.findByGameIdAndDiscardedTrue(gameId);
        return ResponseEntity.ok(discardPile);
    }

    @GetMapping("/game/{gameId}/discard/top")
    public ResponseEntity<?> getTopDiscard(@PathVariable Long gameId) {
        List<Card> topCards = cardRepository.findTopDiscardedCard(gameId);
        if (topCards.isEmpty()) {
            return ResponseEntity.ok(Map.of("message", "No cards in discard pile yet"));
        }
        return ResponseEntity.ok(topCards.get(0));
    }

    @GetMapping("/game/{gameId}/deck/count")
    public ResponseEntity<Map<String, Integer>> getDeckCount(@PathVariable Long gameId) {
        int count = cardRepository.countRemainingCardsInDeck(gameId);
        return ResponseEntity.ok(Map.of("count", count));
    }

    // Admin-only operations for testing and debugging

    @PostMapping("/game/{gameId}/deck/shuffle")
    public ResponseEntity<Map<String, String>> shuffleDeck(@PathVariable Long gameId) {
        // This would call a service method to shuffle the deck
        // Implementation depends on game service
        return ResponseEntity.ok(Map.of("message", "Deck shuffled"));
    }

    @GetMapping("/stats/{gameId}")
    public ResponseEntity<Map<String, Object>> getGameCardStats(@PathVariable Long gameId) {
        List<Card> allCards = cardRepository.findByGameId(gameId);
        List<Card> discardPile = cardRepository.findByGameIdAndDiscardedTrue(gameId);
        int deckCount = cardRepository.countRemainingCardsInDeck(gameId);

        // Count cards by color
        Map<CardColor, Long> colorCounts = allCards.stream()
                .collect(Collectors.groupingBy(Card::getColor, Collectors.counting()));

        // Count cards by type
        Map<CardType, Long> typeCounts = allCards.stream()
                .collect(Collectors.groupingBy(Card::getType, Collectors.counting()));

        return ResponseEntity.ok(Map.of(
                "totalCards", allCards.size(),
                "discardPileSize", discardPile.size(),
                "deckSize", deckCount,
                "colorDistribution", colorCounts,
                "typeDistribution", typeCounts
        ));
    }
}