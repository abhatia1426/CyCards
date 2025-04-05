package project.game;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import project.card.Card;
import project.card.CardColor;
import project.card.CardRepository;
import project.card.CardType;
import project.user.User;
import project.user.UserRepository;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class HandService {

    private static final int INITIAL_CARDS_PER_PLAYER = 7;

    @Autowired
    private PlayerCardRepository playerCardRepository;

    @Autowired
    private CardRepository cardRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private DeckService deckService;

    @Autowired
    private GameRepository gameRepository;

    @Transactional
    public void dealInitialHands(Long gameId, List<Long> playerIds) {
        deckService.createDeck(gameId);
        List<User> players = playerIds.stream()
                .map(id -> userRepository.findById(id).orElse(null))
                .filter(user -> user != null)
                .collect(Collectors.toList());

        for (User player : players) {
            dealCardsToPlayer(player, gameId, INITIAL_CARDS_PER_PLAYER);
        }
    }

    @Transactional
    public List<Card> dealCardsToPlayer(User player, Long gameId, int count) {
        List<Card> drawnCards = drawCards(gameId, count);
        int position = playerCardRepository.countCardsByUserIdAndGameId(player.getId(), gameId);

        for (Card card : drawnCards) {
            PlayerCard playerCard = new PlayerCard(player, card, gameId);
            playerCard.setPositionInHand(position++);
            playerCardRepository.save(playerCard);
        }
        return drawnCards;
    }

    private List<Card> drawCards(Long gameId, int count) {
        List<Card> drawnCards = new java.util.ArrayList<>();
        for (int i = 0; i < count; i++) {
            Card card = deckService.drawCard(gameId);
            if (card != null) {
                drawnCards.add(card);
            } else {
                break;
            }
        }
        return drawnCards;
    }

    public List<PlayerCard> getPlayerHand(Long userId, Long gameId) {
        return playerCardRepository.findByUserIdAndGameId(userId, gameId);
    }

    public List<PlayerCard> getAllHandsInGame(Long gameId) {
        return playerCardRepository.findByGameId(gameId);
    }

    public List<User> getPlayersWithCardCounts(Long gameId) {
        return playerCardRepository.findDistinctUsersByGameId(gameId);
    }

    @Transactional
    public Card playCard(Long userId, Long cardId, Long gameId, String chosenColor) {
        Optional<Game> gameOpt = gameRepository.findById(gameId);
        if (!gameOpt.isPresent() || !gameOpt.get().isCurrentPlayer(userId)) {
            throw new IllegalStateException("Not your turn or invalid game");
        }

        PlayerCard playerCard = playerCardRepository.findByUserIdAndCardIdAndGameId(userId, cardId, gameId);
        if (playerCard == null) {
            throw new IllegalStateException("Card not in your hand");
        }

        Card card = playerCard.getCard();
        Card topCard = deckService.getTopCard(gameId);

        if (topCard != null && !card.canPlayOn(topCard)) {
            throw new IllegalStateException("Card cannot be played");
        }

        if (chosenColor != null && (card.getType() == CardType.WILD || card.getType() == CardType.WILD_DRAW_FOUR)) {
            try {
                CardColor color = CardColor.valueOf(chosenColor.toUpperCase());
                deckService.setWildCardColor(cardId, color);
            } catch (IllegalArgumentException e) {
                throw new IllegalStateException("Invalid color choice");
            }
        }

        playerCardRepository.delete(playerCard);
        deckService.discardCard(cardId, gameId);

        Game game = gameOpt.get();
        handleSpecialCardEffects(game, card);
        game.nextTurn();
        gameRepository.save(game);

        if (hasWon(userId, gameId)) {
            game.completeGame(userId);
            gameRepository.save(game);
        }

        return card;
    }

    private void handleSpecialCardEffects(Game game, Card card) {
        Long nextPlayer; // Declare outside switch for reuse
        switch (card.getType()) {
            case SKIP:
                game.skipTurn();
                break;
            case REVERSE:
                game.reverseDirection();
                break;
            case DRAW_TWO:
                nextPlayer = game.nextTurn();
                dealCardsToPlayer(userRepository.findById(nextPlayer).orElseThrow(), game.getId(), 2);
                game.skipTurn();
                break;
            case WILD_DRAW_FOUR:
                nextPlayer = game.nextTurn();
                dealCardsToPlayer(userRepository.findById(nextPlayer).orElseThrow(), game.getId(), 4);
                game.skipTurn();
                break;
            default:
                break;
        }
    }

    @Transactional
    public Card drawCardForPlayer(Long userId, Long gameId) {
        Optional<User> userOpt = userRepository.findById(userId);
        if (!userOpt.isPresent()) {
            throw new IllegalStateException("User not found");
        }
        User user = userOpt.get();

        Card card = deckService.drawCard(gameId);
        if (card == null) {
            throw new IllegalStateException("Deck is empty");
        }

        int position = playerCardRepository.countCardsByUserIdAndGameId(userId, gameId);
        PlayerCard playerCard = new PlayerCard(user, card, gameId);
        playerCard.setPositionInHand(position);
        playerCardRepository.save(playerCard);

        return card;
    }

    public int getPlayerCardCount(Long userId, Long gameId) {
        return playerCardRepository.countCardsByUserIdAndGameId(userId, gameId);
    }

    public boolean hasUno(Long userId, Long gameId) {
        return getPlayerCardCount(userId, gameId) == 1;
    }

    public boolean hasWon(Long userId, Long gameId) {
        return getPlayerCardCount(userId, gameId) == 0;
    }

    @Transactional
    public void callUno(Long gameId, Long userId) {
        if (!hasUno(userId, gameId)) {
            throw new IllegalStateException("You don’t have one card");
        }
        Game game = gameRepository.findById(gameId).orElseThrow(() -> new IllegalStateException("Game not found"));
        game.setUnoCalled(true);
        gameRepository.save(game);
    }

    @Transactional
    public Map<String, Object> callOutPlayer(Long gameId, Long callerId, Long targetId) {
        Game game = gameRepository.findById(gameId).orElseThrow(() -> new IllegalStateException("Game not found"));
        if (hasUno(targetId, gameId) && !game.getUnoCalled()) {
            dealCardsToPlayer(userRepository.findById(targetId).orElseThrow(), gameId, 2);
            Map<String, Object> result = new HashMap<>();
            result.put("message", "Player " + targetId + " forgot to call UNO, drew 2 cards");
            return result;
        }
        throw new IllegalStateException("No UNO violation detected");
    }
}