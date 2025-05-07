package project.Game;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import project.card.Card;
import project.card.CardColor;
import project.card.CardType;
import project.card.CardRepository;

import java.util.ArrayList;
import java.util.List;

@Service
public class DeckService {

    private static final Logger logger = LoggerFactory.getLogger(DeckService.class);

    @Autowired
    private CardRepository cardRepository;

    @Transactional
    public List<Card> createAndSaveUnoDeckTemplateIfNotExists() {
        if (cardRepository.count() > 0) {
            logger.info("Card template deck already exists in the database. Skipping creation.");
            return List.of();
        }

        logger.info("Creating standard Uno deck template (108 cards)...");
        List<Card> deck = new ArrayList<>();
        CardColor[] colors = {CardColor.RED, CardColor.YELLOW, CardColor.GREEN, CardColor.BLUE};

        for (CardColor color : colors) {
            deck.add(createTemplateCard(color, CardType.NUMBER, "0"));
            for (int num = 1; num <= 9; num++) {
                String value = String.valueOf(num);
                deck.add(createTemplateCard(color, CardType.NUMBER, value));
                deck.add(createTemplateCard(color, CardType.NUMBER, value));
            }
        }

        CardType[] actions = {CardType.SKIP, CardType.REVERSE, CardType.DRAW_TWO};
        for (CardColor color : colors) {
            for (CardType action : actions) {
                deck.add(createTemplateCard(color, action));
                deck.add(createTemplateCard(color, action));
            }
        }

        for (int i = 0; i < 4; i++) {
            deck.add(createTemplateCard(CardColor.WILD, CardType.WILD));
            deck.add(createTemplateCard(CardColor.WILD, CardType.WILD_DRAW_FOUR));
        }

        if (deck.size() == 108) {
            logger.info("Generated {} cards. Saving to database...", deck.size());
            List<Card> savedCards = cardRepository.saveAll(deck);
            logger.info("Successfully saved {} template cards.", savedCards.size());
            return savedCards;
        } else {
            logger.error("Incorrect number of cards generated: {}. Expected 108. Aborting save.", deck.size());
            return List.of();
        }
    }

    private Card createTemplateCard(CardColor color, CardType type, String value) {
        Card card = new Card(color, type, value);
        card.setGameId(null);
        card.setPlayerHoldingCard(null);
        card.setInDeck(true);
        card.setDiscarded(false);
        return card;
    }

    private Card createTemplateCard(CardColor color, CardType type) {
        Card card = new Card(color, type);
        card.setGameId(null);
        card.setPlayerHoldingCard(null);
        card.setInDeck(true);
        card.setDiscarded(false);
        return card;
    }

    public List<Card> getUnoCardBlueprint() {
        List<Card> blueprintDeck = new ArrayList<>();
        CardColor[] colors = {CardColor.RED, CardColor.YELLOW, CardColor.GREEN, CardColor.BLUE};

        for (CardColor color : colors) {
            blueprintDeck.add(new Card(color, CardType.NUMBER, "0"));
            for (int num = 1; num <= 9; num++) {
                String value = String.valueOf(num);
                blueprintDeck.add(new Card(color, CardType.NUMBER, value));
                blueprintDeck.add(new Card(color, CardType.NUMBER, value));
            }
        }
        CardType[] actionTypes = {CardType.SKIP, CardType.REVERSE, CardType.DRAW_TWO};
        for (CardColor color : colors) {
            for (CardType actionType : actionTypes) {
                blueprintDeck.add(new Card(color, actionType));
                blueprintDeck.add(new Card(color, actionType));
            }
        }
        for (int i = 0; i < 4; i++) {
            blueprintDeck.add(new Card(CardColor.WILD, CardType.WILD));
            blueprintDeck.add(new Card(CardColor.WILD, CardType.WILD_DRAW_FOUR));
        }
        logger.info("Generated Uno card blueprint with {} cards.", blueprintDeck.size());
        return blueprintDeck;
    }
}