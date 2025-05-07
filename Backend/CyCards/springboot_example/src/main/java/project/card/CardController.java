package project.card;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import project.Game.DeckService;
import org.springframework.http.HttpStatus;


import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/cards")
public class CardController {

    private final CardRepository cardRepository;
    private final DeckService deckService;

    @Autowired
    public CardController(CardRepository cardRepository, DeckService deckService) {
        this.cardRepository = cardRepository;
        this.deckService = deckService;
    }

    @GetMapping("/game/{gameId}")
    public ResponseEntity<List<Card>> getCardsByGameId(@PathVariable Long gameId) {
        List<Card> cards = cardRepository.findByGameIdOrderByIdDesc(gameId);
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
        int count = (int) cardRepository.countRemainingCardsInDeck(gameId);
        return ResponseEntity.ok(Map.of("count", count));
    }

    @PostMapping("/game/{gameId}/deck/shuffle")
    public ResponseEntity<Map<String, String>> shuffleDeck(@PathVariable Long gameId) {
        // Actual shuffle logic should be in GameService when a game starts
        return ResponseEntity.ok(Map.of("message", "Deck shuffle logic belongs in GameService"));
    }

    @GetMapping("/stats/{gameId}")
    public ResponseEntity<Map<String, Object>> getGameCardStats(@PathVariable Long gameId) {
        List<Card> allCards = cardRepository.findByGameIdOrderByIdDesc(gameId);
        List<Card> discardPile = cardRepository.findByGameIdAndDiscardedTrue(gameId);
        int deckCount = (int) cardRepository.countRemainingCardsInDeck(gameId);

        Map<CardColor, Long> colorCounts = allCards.stream()
                .filter(card -> card.getColor() != null) // Exclude null colors before grouping
                .collect(Collectors.groupingBy(Card::getColor, Collectors.counting()));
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

    @PostMapping("/create-deck")
    public ResponseEntity<?> createDeckTemplate() {
        try {
            List<Card> createdCards = deckService.createAndSaveUnoDeckTemplateIfNotExists();
            if (createdCards.isEmpty() && cardRepository.count() > 0) {
                return ResponseEntity.ok(Map.of("message", "Deck template already exists. No new cards created. Total cards: " + cardRepository.count()));
            } else if (!createdCards.isEmpty()) {
                return ResponseEntity.status(HttpStatus.CREATED).body(Map.of(
                        "message", "Successfully created Uno deck template.",
                        "cardsCreated", createdCards.size()
                ));
            } else {
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of("message", "Failed to create deck template."));
            }
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("message", "Error creating deck template: " + e.getMessage()));
        }
    }
}