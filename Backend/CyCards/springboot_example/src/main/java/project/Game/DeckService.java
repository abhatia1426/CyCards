package project.Game;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import project.card.Card;
import project.card.CardColor;
import project.card.CardRepository;
import project.card.CardType;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

/**
 * Service class for managing the deck of cards in the UNO game.
 */
@Service
public class DeckService {

    @Autowired
    private CardRepository cardRepository;

    /**
     * Creates a new UNO deck with all the standard cards.
     * @param gameId The ID of the game to associate these cards with
     * @return List of cards in the shuffled deck
     */
    @Transactional
    public List<Card> createDeck(Long gameId) {
        List<Card> deck = new ArrayList<>();

        // Create number cards (0-9) in each color
        for (CardColor color : new CardColor[] {CardColor.RED, CardColor.YELLOW, CardColor.GREEN, CardColor.BLUE}) {
            // Add one 0 card per color
            Card zeroCard = new Card(color, CardType.NUMBER, "0");
            zeroCard.setGameId(gameId);
            deck.add(zeroCard);

            // Add two of each 1-9 per color
            for (int num = 1; num <= 9; num++) {
                Card card1 = new Card(color, CardType.NUMBER, String.valueOf(num));
                Card card2 = new Card(color, CardType.NUMBER, String.valueOf(num));
                card1.setGameId(gameId);
                card2.setGameId(gameId);
                deck.add(card1);
                deck.add(card2);
            }
        }

        // Action cards: Two of each (Skip, Reverse, Draw Two) per color
        CardType[] actionTypes = {CardType.SKIP, CardType.REVERSE, CardType.DRAW_TWO};
        for (CardColor color : new CardColor[] {CardColor.RED, CardColor.YELLOW, CardColor.GREEN, CardColor.BLUE}) {
            for (CardType actionType : actionTypes) {
                Card card1 = new Card(color, actionType);
                Card card2 = new Card(color, actionType);
                card1.setGameId(gameId);
                card2.setGameId(gameId);
                deck.add(card1);
                deck.add(card2);
            }
        }

        // Wild cards: Four Wild, Four Wild Draw Four
        for (int i = 0; i < 4; i++) {
            Card wildCard = new Card(CardColor.WILD, CardType.WILD);
            Card wildDrawFourCard = new Card(CardColor.WILD, CardType.WILD_DRAW_FOUR);
            wildCard.setGameId(gameId);
            wildDrawFourCard.setGameId(gameId);
            deck.add(wildCard);
            deck.add(wildDrawFourCard);
        }

        // Shuffle the deck
        Collections.shuffle(deck);

        // Save to database
        cardRepository.saveAll(deck);

        return deck;
    }

    /**
     * Draws a card from the deck for the specified game.
     * @param gameId The ID of the game
     * @return The drawn card or null if the deck is empty
     */
    @Transactional
    public Card drawCard(Long gameId) {
        List<Card> cardsInDeck = cardRepository.findByGameIdAndInDeckTrue(gameId);

        if (cardsInDeck.isEmpty()) {
            // If the deck is empty, reshuffle the discard pile (except the top card)
            reshuffleDiscardPile(gameId);
            cardsInDeck = cardRepository.findByGameIdAndInDeckTrue(gameId);

            // If still empty after reshuffling, return null
            if (cardsInDeck.isEmpty()) {
                return null;
            }
        }

        // Get the top card from the deck
        Card drawnCard = cardsInDeck.get(0);
        drawnCard.setInDeck(false);
        cardRepository.save(drawnCard);

        return drawnCard;
    }

    /**
     * Reshuffles the discard pile (except the top card) back into the deck.
     * @param gameId The ID of the game
     */
    @Transactional
    public void reshuffleDiscardPile(Long gameId) {
        List<Card> discardPile = cardRepository.findDiscardPileByGameId(gameId);

        if (discardPile.size() <= 1) {
            // Not enough cards to reshuffle
            return;
        }

        // Keep the top card of the discard pile
        Card topCard = discardPile.get(0);

        // Move all other cards back to the deck
        for (int i = 1; i < discardPile.size(); i++) {
            Card card = discardPile.get(i);
            card.setDiscarded(false);
            card.setInDeck(true);
            cardRepository.save(card);
        }

        // Reshuffle the deck (fetch again to get updated state)
        List<Card> newDeck = cardRepository.findByGameIdAndInDeckTrue(gameId);
        Collections.shuffle(newDeck);
        cardRepository.saveAll(newDeck);
    }

    /**
     * Places a card on the discard pile.
     * @param cardId The ID of the card to discard
     * @param gameId The ID of the game
     * @return The discarded card
     */
    @Transactional
    public Card discardCard(Long cardId, Long gameId) {
        Optional<Card> cardOpt = cardRepository.findById(cardId);
        if (cardOpt.isPresent()) {
            Card card = cardOpt.get();
            if (card.getGameId().equals(gameId)) {
                card.setDiscarded(true);
                card.setInDeck(false);
                return cardRepository.save(card);
            }
        }
        return null;
    }

    /**
     * Sets the color of a wild card after it's played.
     * @param cardId The ID of the wild card
     * @param color The chosen color
     * @return The updated card
     */
    @Transactional
    public Card setWildCardColor(Long cardId, CardColor color) {
        Optional<Card> cardOpt = cardRepository.findById(cardId);
        if (cardOpt.isPresent()) {
            Card card = cardOpt.get();
            if (card.getType() == CardType.WILD || card.getType() == CardType.WILD_DRAW_FOUR) {
                card.setColor(color);
                return cardRepository.save(card);
            }
        }
        return null;
    }

    /**
     * Gets the top card from the discard pile.
     * @param gameId The ID of the game
     * @return The top card of the discard pile
     */
    public Card getTopCard(Long gameId) {
        List<Card> discardPile = cardRepository.findDiscardPileByGameId(gameId);
        return discardPile.isEmpty() ? null : discardPile.get(0);
    }

    /**
     * Counts the remaining cards in the deck.
     * @param gameId The ID of the game
     * @return The number of cards left in the deck
     */
    public long countRemainingCards(Long gameId) {
        return cardRepository.countRemainingCardsInDeck(gameId);
    }
}