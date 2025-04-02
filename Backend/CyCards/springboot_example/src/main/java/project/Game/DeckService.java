package project.Game;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.logging.Logger;

@Service
public class DeckService {

    private static final Logger LOGGER = Logger.getLogger(DeckService.class.getName());

    @Autowired
    private CardRepository cardRepository;

    /**
     * Create a standard Uno deck and save it to the database
     *
     * @return The list of cards created
     */
    @Transactional
    public List<Card> createStandardDeck() {
        LOGGER.info("Creating standard Uno deck");

        List<Card> deck = generateStandardDeck();
        saveCards(deck);

        LOGGER.info("Created and saved standard Uno deck with " + deck.size() + " cards");
        return deck;
    }

    /**
     * Create a shuffled Uno deck for a new game
     *
     * @return The shuffled deck of cards
     */
    public List<Card> createShuffledDeck() {
        LOGGER.info("Creating shuffled deck for new game");

        // Get all cards from database
        List<Card> allCards = cardRepository.findAll();

        if (allCards.isEmpty()) {
            LOGGER.info("No cards found in database - creating new standard deck");
            allCards = createStandardDeck();
        }

        // Create a copy of the cards to work with
        List<Card> gameDeck = new ArrayList<>(allCards.size());

        // Reset card state and add to game deck
        for (Card card : allCards) {
            Card gameCard = new Card(card.getType(), card.getColor(), card.getValue());
            gameCard.setId(card.getId());
            gameCard.setInDeck(true);
            gameCard.setInDiscard(false);
            gameCard.setActiveColor(null);
            gameDeck.add(gameCard);
        }

        // Shuffle the deck
        Collections.shuffle(gameDeck);
        LOGGER.info("Created shuffled deck with " + gameDeck.size() + " cards");

        return gameDeck;
    }

    /**
     * Generate a standard Uno deck (108 cards) without saving to database
     *
     * @return The list of cards in a standard Uno deck
     */
    private List<Card> generateStandardDeck() {
        List<Card> deck = new ArrayList<>(108); // Standard Uno deck has 108 cards

        String[] colors = {"RED", "YELLOW", "GREEN", "BLUE"};

        // Number cards: One 0 and two each of 1-9 for each color (total: 76 cards)
        for (String color : colors) {
            // One 0 card per color
            deck.add(new Card("NUMBER", color, "0"));

            // Two of each 1-9 per color
            for (int num = 1; num <= 9; num++) {
                String value = String.valueOf(num);
                deck.add(new Card("NUMBER", color, value));
                deck.add(new Card("NUMBER", color, value));
            }
        }

        // Special cards: Two each of Skip, Reverse, Draw Two for each color (total: 24 cards)
        String[] specialActions = {"SKIP", "REVERSE", "DRAW_TWO"};
        for (String color : colors) {
            for (String action : specialActions) {
                deck.add(new Card("SPECIAL", color, action));
                deck.add(new Card("SPECIAL", color, action));
            }
        }

        // Wild cards: Four each of Wild and Wild Draw Four (total: 8 cards)
        for (int i = 0; i < 4; i++) {
            deck.add(new Card("WILD", null, "WILD"));
            deck.add(new Card("WILD", null, "WILD_DRAW_FOUR"));
        }

        LOGGER.info("Generated standard Uno deck with " + deck.size() + " cards");
        return deck;
    }

    /**
     * Save a list of cards to the database
     *
     * @param cards The list of cards to save
     * @return The saved cards
     */
    @Transactional
    public List<Card> saveCards(List<Card> cards) {
        LOGGER.info("Saving " + cards.size() + " cards to database");
        return cardRepository.saveAll(cards);
    }

    /**
     * Shuffle the discard pile into a new deck
     *
     * @return The shuffled deck
     */
    @Transactional
    public List<Card> shuffleDiscardIntoDeck() {
        LOGGER.info("Shuffling discard pile into new deck");

        // Get all cards in the discard pile
        List<Card> discardPile = cardRepository.findByInDiscard(true);

        if (discardPile.isEmpty()) {
            LOGGER.warning("No cards in discard pile to shuffle");
            return Collections.emptyList();
        }

        // Reset all cards to be in the deck
        for (Card card : discardPile) {
            card.setInDeck(true);
            card.setInDiscard(false);
            card.setActiveColor(null); // Reset any active color on wild cards
        }

        // Shuffle the cards
        Collections.shuffle(discardPile);

        // Save the updated cards
        cardRepository.saveAll(discardPile);

        LOGGER.info("Shuffled " + discardPile.size() + " cards from discard pile into deck");
        return discardPile;
    }

    /**
     * Move a card from the deck to the discard pile
     *
     * @param cardId The ID of the card to move
     * @return The updated card
     */
    @Transactional
    public Card moveCardToDiscard(Long cardId) {
        LOGGER.info("Moving card " + cardId + " to discard pile");

        Card card = cardRepository.findById(cardId)
                .orElseThrow(() -> new IllegalArgumentException("Card not found: " + cardId));

        card.setInDeck(false);
        card.setInDiscard(true);

        return cardRepository.save(card);
    }

    /**
     * Draw a card from the deck
     *
     * @return The drawn card, or null if the deck is empty
     */
    @Transactional
    public Card drawCard() {
        LOGGER.info("Drawing card from deck");

        List<Card> deckCards = cardRepository.findByInDeck(true);

        if (deckCards.isEmpty()) {
            LOGGER.warning("No cards in deck to draw");
            return null;
        }

        // Get the top card from the deck
        Card drawnCard = deckCards.get(0);

        // Update the card state
        drawnCard.setInDeck(false);
        cardRepository.save(drawnCard);

        LOGGER.info("Drew card: " + drawnCard);
        return drawnCard;
    }

    /**
     * Reset all cards in the database to their initial state
     */
    @Transactional
    public void resetAllCards() {
        LOGGER.info("Resetting all cards to initial state");

        List<Card> allCards = cardRepository.findAll();

        for (Card card : allCards) {
            card.setInDeck(true);
            card.setInDiscard(false);
            card.setActiveColor(null);
        }

        cardRepository.saveAll(allCards);
        LOGGER.info("Reset " + allCards.size() + " cards to initial state");
    }
}