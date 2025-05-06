package project.Game;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import project.Game.dto.GameStateDto;
import project.Game.dto.LobbyUpdateDto;
import project.Game.dto.PlayerHandDto;
import project.card.Card;
import project.card.CardColor;
import project.card.CardRepository;
import project.card.CardType;
import project.user.User;
import project.user.UserRepository;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

@Service
public class GameService {

    private static final Logger logger = LoggerFactory.getLogger(GameService.class);
    private static final int MAX_PLAYERS = 4;
    private static final int MIN_PLAYERS = 2;
    public static final int INITIAL_HAND_SIZE = 7;

    private final GameRepository gameRepository;
    private final CardRepository cardRepository;
    private final UserRepository userRepository;
    private final SimpMessagingTemplate messagingTemplate;
    private final DeckService deckService;

    @Autowired
    public GameService(GameRepository gameRepository,
                       CardRepository cardRepository,
                       UserRepository userRepository,
                       SimpMessagingTemplate messagingTemplate,
                       DeckService deckService) {
        this.gameRepository = gameRepository;
        this.cardRepository = cardRepository;
        this.userRepository = userRepository;
        this.messagingTemplate = messagingTemplate;
        this.deckService = deckService;
    }

    private String generateUniqueInvitationCode() {
        Random random = new SecureRandom();
        String code;
        int attempts = 0;
        int maxAttempts = 100;
        do {
            int number = random.nextInt(100000);
            code = String.format("%05d", number);
            attempts++;
            if (attempts > maxAttempts) {
                logger.error("Failed to generate a unique 5-digit numeric invitation code after {} attempts.", maxAttempts);
                throw new IllegalStateException("Could not generate a unique 5-digit numeric invitation code.");
            }
        } while (gameRepository.existsByInvitationCode(code));
        return code;
    }

    @Transactional
    public Game createGame(User creator) {
        if (creator == null) {
            throw new IllegalArgumentException("Creator cannot be null.");
        }
        User managedCreator = userRepository.findById(creator.getId())
                .orElseThrow(() -> new IllegalArgumentException("Creator user not found with ID: " + creator.getId()));

        String invitationCode = generateUniqueInvitationCode();
        Game game = new Game(managedCreator, invitationCode);
        Game savedGame = gameRepository.save(game);
        logger.info("Game created with ID: {} and 5-Digit Invitation Code: {} by User: {}",
                savedGame.getId(), savedGame.getInvitationCode(), managedCreator.getUsername());

        LobbyUpdateDto lobbyUpdate = new LobbyUpdateDto(savedGame, "Lobby created by " + managedCreator.getUsername());
        messagingTemplate.convertAndSend("/topic/lobby/" + savedGame.getInvitationCode(), lobbyUpdate);
        return savedGame;
    }

    @Transactional
    public Game joinGame(String invitationCode, User joiningUser) {
        if (joiningUser == null) {
            throw new IllegalArgumentException("Joining user cannot be null.");
        }
        User managedJoiningUser = userRepository.findById(joiningUser.getId())
                .orElseThrow(() -> new IllegalArgumentException("Joining user not found with ID: " + joiningUser.getId()));

        Game game = gameRepository.findByInvitationCode(invitationCode)
                .orElseThrow(() -> new GameNotFoundException("Game not found with invitation code: " + invitationCode));

        if (game.getStatus() != Game.Status.WAITING) {
            throw new GameStateException("Game is not in WAITING state. Current state: " + game.getStatus());
        }
        if (game.getPlayers().size() >= MAX_PLAYERS) {
            throw new GameFullException("Game lobby is full. Max players: " + MAX_PLAYERS);
        }
        if (game.hasPlayer(managedJoiningUser)) {
            throw new PlayerAlreadyInGameException("User " + managedJoiningUser.getUsername() + " is already in this game.");
        }

        game.getPlayers().add(managedJoiningUser);
        Game updatedGame = gameRepository.save(game);
        logger.info("User {} joined game with ID: {}", managedJoiningUser.getUsername(), updatedGame.getId());
        LobbyUpdateDto lobbyUpdate = new LobbyUpdateDto(updatedGame, managedJoiningUser.getUsername() + " joined the lobby.");
        messagingTemplate.convertAndSend("/topic/lobby/" + updatedGame.getInvitationCode(), lobbyUpdate);
        return updatedGame;
    }

    @Transactional
    public Game startGame(String invitationCode, User startingUser) {
        Game game = gameRepository.findByInvitationCode(invitationCode)
                .orElseThrow(() -> new GameNotFoundException("Game not found with invitation code: " + invitationCode));

        if (!game.isCreator(startingUser)) {
            throw new GameRuleException("Only the game creator can start the game.");
        }
        if (game.getStatus() != Game.Status.WAITING) {
            throw new GameStateException("Game can only be started if it's in WAITING state.");
        }
        if (game.getPlayers().size() < MIN_PLAYERS || game.getPlayers().size() > MAX_PLAYERS) {
            throw new GameRuleException("Game requires " + MIN_PLAYERS + "-" + MAX_PLAYERS + " players to start. Currently: " + game.getPlayers().size());
        }

        List<Card> blueprintCards = deckService.getUnoCardBlueprint();
        List<Card> gameSpecificCards = new ArrayList<>();
        for (Card blueprintCard : blueprintCards) {
            Card gameCard = new Card(blueprintCard.getColor(), blueprintCard.getType(), blueprintCard.getValue());
            gameCard.setGameId(game.getId());
            gameCard.setInDeck(true);
            gameCard.setPlayerHoldingCard(null);
            gameCard.setDiscarded(false);
            gameSpecificCards.add(gameCard);
        }
        cardRepository.saveAll(gameSpecificCards);
        logger.info("Created and saved {} cards for game {}", gameSpecificCards.size(), game.getId());

        List<Card> deckToShuffle = cardRepository.findByGameIdAndInDeckTrue(game.getId());
        Collections.shuffle(deckToShuffle);

        List<User> playerList = new ArrayList<>(game.getPlayers());
        List<Card> cardsToUpdateAfterDealing = new ArrayList<>();

        for (User player : playerList) {
            List<Card> playerHand = new ArrayList<>();
            for (int i = 0; i < INITIAL_HAND_SIZE; i++) {
                if (deckToShuffle.isEmpty()) {
                    throw new GameRuleException("Not enough cards in deck to deal initial hands.");
                }
                Card dealtCard = deckToShuffle.remove(0);
                dealtCard.setPlayerHoldingCard(player);
                dealtCard.setInDeck(false);
                cardsToUpdateAfterDealing.add(dealtCard);
                playerHand.add(dealtCard);
            }
            messagingTemplate.convertAndSendToUser(
                    player.getUsername(),
                    "/queue/hand",
                    new PlayerHandDto(playerHand)
            );
            logger.info("Dealt {} cards to player {}", playerHand.size(), player.getUsername());
        }
        if(!cardsToUpdateAfterDealing.isEmpty()){
            cardRepository.saveAll(cardsToUpdateAfterDealing);
        }

        Card firstTopCard = null;
        do {
            if (deckToShuffle.isEmpty()) {
                throw new GameRuleException("Deck empty or only Wild Draw Four cards left for initial flip.");
            }
            firstTopCard = deckToShuffle.remove(0);
            if (firstTopCard.getType() == CardType.WILD_DRAW_FOUR) {
                deckToShuffle.add(firstTopCard);
                Collections.shuffle(deckToShuffle);
                firstTopCard = null;
            }
        } while (firstTopCard == null);

        firstTopCard.setInDeck(false);
        firstTopCard.setDiscarded(true);
        cardRepository.save(firstTopCard);
        game.setCurrentTopCard(firstTopCard);
        game.setChosenWildColor(null);
        logger.info("First card on discard pile: {}", firstTopCard);

        User firstPlayer = playerList.get(0);
        game.setCurrentPlayer(firstPlayer);

        if (firstTopCard.getType() == CardType.WILD) {
            logger.info("First card is WILD. {} must choose a color.", firstPlayer.getUsername());
        } else if (firstTopCard.getType() == CardType.REVERSE) {
            game.setDirectionClockwise(!game.isDirectionClockwise());
            logger.info("Game direction reversed by first card.");
            if (playerList.size() == 2) {
                game.setCurrentPlayer(determineNextPlayer(game, playerList));
                logger.info("Reverse (2 players) acts as Skip. Next player: {}", game.getCurrentPlayer().getUsername());
            }
        } else if (firstTopCard.getType() == CardType.SKIP) {
            game.setCurrentPlayer(determineNextPlayer(game, playerList));
            logger.info("First player {} skipped by first card. Next player: {}", firstPlayer.getUsername(), game.getCurrentPlayer().getUsername());
        } else if (firstTopCard.getType() == CardType.DRAW_TWO) {
            logger.info("Player {}'s turn will be to draw 2 cards due to first card.", firstPlayer.getUsername());
        }

        game.setStatus(Game.Status.IN_PROGRESS);
        game.setStartedAt(LocalDateTime.now());
        Game startedGame = gameRepository.save(game);

        GameStateDto gameStateDto = new GameStateDto(startedGame, "Game started! It's " + startedGame.getCurrentPlayer().getUsername() + "'s turn.");
        Map<String, Integer> cardCounts = new HashMap<>();
        for(User p : startedGame.getPlayers()){
            cardCounts.put(p.getUsername(), cardRepository.findByGameIdAndPlayerHoldingCard(startedGame.getId(), p).size());
        }
        gameStateDto.setPlayerCardCounts(cardCounts);
        messagingTemplate.convertAndSend("/topic/game/" + startedGame.getInvitationCode(), gameStateDto);
        logger.info("Game {} started. Current player: {}. Top card: {}",
                startedGame.getId(), startedGame.getCurrentPlayer().getUsername(), startedGame.getCurrentTopCard());

        return startedGame;
    }

    @Transactional
    public Game playCard(String invitationCode, User player, Long cardIdToPlay, CardColor chosenWildColor) {
        Game game = gameRepository.findByInvitationCode(invitationCode)
                .orElseThrow(() -> new GameNotFoundException("Game not found with invitation code: " + invitationCode));

        if (game.getStatus() != Game.Status.IN_PROGRESS) {
            throw new GameStateException("Game is not currently in progress.");
        }
        if (game.getCurrentPlayer() == null || game.getCurrentPlayer().getId() != player.getId()) {
            throw new GameRuleException("It's not your turn. Current player: " + (game.getCurrentPlayer() != null ? game.getCurrentPlayer().getUsername() : "None"));
        }

        Card cardToPlay = cardRepository.findById(cardIdToPlay)
                .orElseThrow(() -> new GameRuleException("Card with ID " + cardIdToPlay + " not found."));

        if (cardToPlay.getPlayerHoldingCard() == null || cardToPlay.getPlayerHoldingCard().getId() != player.getId() ||
                cardToPlay.getGameId() == null || !cardToPlay.getGameId().equals(game.getId())) {
            throw new GameRuleException("Player " + player.getUsername() + " does not own card ID " + cardIdToPlay + " in this game, or card is not in hand.");
        }

        Card currentTopCard = game.getCurrentTopCard();
        if (currentTopCard == null) {
            throw new GameStateException("Discard pile is empty. This should not happen in an active game.");
        }

        Card effectiveTopCard = new Card(currentTopCard.getColor(), currentTopCard.getType(), currentTopCard.getValue());
        if((currentTopCard.getType() == CardType.WILD || currentTopCard.getType() == CardType.WILD_DRAW_FOUR) && game.getChosenWildColor() != null) {
            effectiveTopCard.setColor(game.getChosenWildColor());
        }

        if (!cardToPlay.canPlayOn(effectiveTopCard)) {
            throw new GameRuleException("Card " + cardToPlay + " cannot be played on " + effectiveTopCard +
                    (game.getChosenWildColor() != null ? " (Chosen color: " + game.getChosenWildColor() + ")" : ""));
        }

        logger.info("Player {} plays card: {} on {}", player.getUsername(), cardToPlay, currentTopCard);

        cardToPlay.setPlayerHoldingCard(null);
        cardToPlay.setDiscarded(true);
        cardRepository.save(cardToPlay);

        game.setCurrentTopCard(cardToPlay);
        if (cardToPlay.getType() == CardType.WILD || cardToPlay.getType() == CardType.WILD_DRAW_FOUR) {
            if (chosenWildColor == null || chosenWildColor == CardColor.WILD) {
                throw new GameRuleException("A color must be chosen when playing a Wild card.");
            }
            game.setChosenWildColor(chosenWildColor);
            logger.info("Player {} chose color: {}", player.getUsername(), chosenWildColor);
        } else {
            game.setChosenWildColor(null);
        }

        List<User> playersInOrder = new ArrayList<>(game.getPlayers());
        User nextPlayerAfterPlay = determineNextPlayer(game, playersInOrder); // Who would be next if no effect

        boolean turnSkipped = false;
        int cardsToDrawForNext = 0;
        User playerToDraw = nextPlayerAfterPlay; // By default, the next player is affected

        switch (cardToPlay.getType()) {
            case REVERSE:
                game.setDirectionClockwise(!game.isDirectionClockwise());
                logger.info("Game direction reversed by {}.", player.getUsername());
                if (game.getPlayers().size() == 2) {
                    // In a 2-player game, Reverse acts like a Skip. The 'next' player is skipped.
                    // 'playerToDraw' remains nextPlayerAfterPlay, who is effectively the current player again after direction change.
                    // So the turn goes back to the player who played the Reverse.
                    nextPlayerAfterPlay = player; // The player who played the Reverse gets the turn again
                    turnSkipped = true; // Conceptually, the other player is skipped.
                }
                // For >2 players, nextPlayerAfterPlay is correct after direction change.
                break;
            case SKIP:
                nextPlayerAfterPlay = determineNextPlayer(new GameWrapper(game, playerToDraw), playersInOrder); // Skip playerToDraw
                turnSkipped = true;
                logger.info("Player {}'s turn skipped by {}.", playerToDraw.getUsername(), player.getUsername());
                break;
            case DRAW_TWO:
                cardsToDrawForNext = 2;
                turnSkipped = true;
                logger.info("Player {} must draw 2 cards and is skipped, due to card played by {}.", playerToDraw.getUsername(), player.getUsername());
                break;
            case WILD_DRAW_FOUR:
                cardsToDrawForNext = 4;
                turnSkipped = true;
                logger.info("Player {} must draw 4 cards and is skipped, due to card played by {}.", playerToDraw.getUsername(), player.getUsername());
                break;
            default:
                break;
        }

        if (cardsToDrawForNext > 0) {
            List<Card> drawnHandForAffectedPlayer = drawCardsForPlayer(game, playerToDraw, cardsToDrawForNext);
            messagingTemplate.convertAndSendToUser(
                    playerToDraw.getUsername(),
                    "/queue/hand",
                    new PlayerHandDto(drawnHandForAffectedPlayer)
            );
            messagingTemplate.convertAndSendToUser(
                    playerToDraw.getUsername(),
                    "/queue/game-events",
                    "You drew " + cardsToDrawForNext + " cards due to " + cardToPlay.getType() + " played by " + player.getUsername() + ". Your turn is skipped."
            );
        }

        if(turnSkipped && (cardToPlay.getType() == CardType.SKIP || cardToPlay.getType() == CardType.DRAW_TWO || cardToPlay.getType() == CardType.WILD_DRAW_FOUR || (cardToPlay.getType() == CardType.REVERSE && game.getPlayers().size() == 2))) {
            game.setCurrentPlayer(determineNextPlayer(new GameWrapper(game, playerToDraw), playersInOrder));
        } else {
            game.setCurrentPlayer(nextPlayerAfterPlay);
        }


        List<Card> cardsInHandOfPlayerWhoPlayed = cardRepository.findByGameIdAndPlayerHoldingCard(game.getId(), player);
        if (cardsInHandOfPlayerWhoPlayed.isEmpty()) {
            game.setStatus(Game.Status.COMPLETED);
            game.setCompletedAt(LocalDateTime.now());
            logger.info("Player {} has won the game {}!", player.getUsername(), game.getInvitationCode());
        }

        Game updatedGame = gameRepository.save(game);

        String eventMessage = player.getUsername() + " played " + cardToPlay.toString() +
                ( (cardToPlay.getType() == CardType.WILD || cardToPlay.getType() == CardType.WILD_DRAW_FOUR) ? " and chose " + game.getChosenWildColor() : "");
        if(game.getStatus() == Game.Status.COMPLETED){
            eventMessage = player.getUsername() + " played their last card and won the game!";
        } else if (cardsToDrawForNext > 0) {
            eventMessage += ". " + playerToDraw.getUsername() + " draws " + cardsToDrawForNext + " and is skipped.";
        } else if (turnSkipped && cardToPlay.getType() == CardType.SKIP) {
            eventMessage += ". " + playerToDraw.getUsername() + "'s turn was skipped.";
        } else if (turnSkipped && cardToPlay.getType() == CardType.REVERSE && game.getPlayers().size() == 2) {
            eventMessage += ". " + playerToDraw.getUsername() + "'s turn was skipped (Reverse in 2-player game).";
        }

        if(game.getStatus() != Game.Status.COMPLETED && game.getCurrentPlayer() != null) {
            eventMessage += " It's now " + game.getCurrentPlayer().getUsername() + "'s turn.";
        }


        GameStateDto gameStateDto = new GameStateDto(updatedGame, eventMessage);
        Map<String, Integer> cardCounts = new HashMap<>();
        for(User p : updatedGame.getPlayers()){
            cardCounts.put(p.getUsername(), cardRepository.findByGameIdAndPlayerHoldingCard(updatedGame.getId(), p).size());
        }
        gameStateDto.setPlayerCardCounts(cardCounts);
        messagingTemplate.convertAndSend("/topic/game/" + updatedGame.getInvitationCode(), gameStateDto);

        if (updatedGame.getStatus() == Game.Status.COMPLETED) {
            for (User p : updatedGame.getPlayers()) {
                messagingTemplate.convertAndSendToUser(
                        p.getUsername(),
                        "/queue/game-over",
                        Map.of("winner", player.getUsername(), "message", player.getUsername() + " has won!")
                );
            }
        }
        return updatedGame;
    }

    @Transactional
    public Game drawCard(String invitationCode, User player) {
        Game game = gameRepository.findByInvitationCode(invitationCode)
                .orElseThrow(() -> new GameNotFoundException("Game not found with invitation code: " + invitationCode));

        if (game.getStatus() != Game.Status.IN_PROGRESS) {
            throw new GameStateException("Game is not currently in progress.");
        }
        if (game.getCurrentPlayer() == null || game.getCurrentPlayer().getId() != player.getId()) {
            throw new GameRuleException("It's not your turn to draw.");
        }

        List<Card> drawnCards = drawCardsForPlayer(game, player, 1);

        if (drawnCards.isEmpty()) {
            logger.error("No cards were drawn for player {} in game {}. This indicates a problem.", player.getUsername(), game.getInvitationCode());
            throw new GameRuleException("Failed to draw a card. The deck might be critically empty.");
        }

        Card theDrawnCard = drawnCards.get(0);
        logger.info("Player {} drew a card: {} in game {}", player.getUsername(), theDrawnCard, game.getInvitationCode());

        List<Card> fullHandAfterDraw = cardRepository.findByGameIdAndPlayerHoldingCard(game.getId(), player);
        messagingTemplate.convertAndSendToUser(
                player.getUsername(),
                "/queue/hand",
                new PlayerHandDto(fullHandAfterDraw)
        );
        messagingTemplate.convertAndSendToUser(
                player.getUsername(),
                "/queue/game-events",
                "You drew: " + theDrawnCard.toString()
        );

        List<User> playersInOrder = new ArrayList<>(game.getPlayers());
        User nextPlayer = determineNextPlayer(game, playersInOrder);
        game.setCurrentPlayer(nextPlayer);

        Game updatedGame = gameRepository.save(game);

        String eventMessage = player.getUsername() + " drew a card. It's now " + nextPlayer.getUsername() + "'s turn.";
        GameStateDto gameStateDto = new GameStateDto(updatedGame, eventMessage);
        Map<String, Integer> cardCounts = new HashMap<>();
        for(User p : updatedGame.getPlayers()){
            cardCounts.put(p.getUsername(), cardRepository.findByGameIdAndPlayerHoldingCard(updatedGame.getId(), p).size());
        }
        gameStateDto.setPlayerCardCounts(cardCounts);
        messagingTemplate.convertAndSend("/topic/game/" + updatedGame.getInvitationCode(), gameStateDto);

        return updatedGame;
    }

    private List<Card> drawCardsForPlayer(Game game, User player, int numberOfCards) {
        logger.info("Player {} needs to draw {} cards for game {}", player.getUsername(), numberOfCards, game.getId());
        List<Card> gameDeck = cardRepository.findByGameIdAndInDeckTrue(game.getId());

        List<Card> newlyDrawnCards = new ArrayList<>();
        List<Card> cardsToUpdateInRepo = new ArrayList<>();

        for (int i = 0; i < numberOfCards; i++) {
            if (gameDeck.isEmpty()) {
                logger.warn("Deck is empty for game {} while {} is drawing. Attempting to reshuffle discard pile.", game.getId(), player.getUsername());
                gameDeck = reshuffleDiscardPile(game);
                if (gameDeck.isEmpty()) {
                    logger.error("Deck and discard pile are empty for game {}. Cannot draw cards for {}.", game.getId(), player.getUsername());
                    throw new GameRuleException("Cannot draw cards, deck and discard pile are empty.");
                }
            }
            Collections.shuffle(gameDeck); // Shuffle before each draw from main deck
            Card drawnCard = gameDeck.remove(0);
            drawnCard.setPlayerHoldingCard(player);
            drawnCard.setInDeck(false);
            newlyDrawnCards.add(drawnCard);
            cardsToUpdateInRepo.add(drawnCard);
        }

        if (!cardsToUpdateInRepo.isEmpty()) {
            cardRepository.saveAll(cardsToUpdateInRepo);
            logger.info("Saved {} drawn cards to player {}'s hand for game {}", cardsToUpdateInRepo.size(), player.getUsername(), game.getId());
        }
        return newlyDrawnCards;
    }

    private List<Card> reshuffleDiscardPile(Game game) {
        logger.info("Reshuffling discard pile for game {}", game.getId());
        List<Card> discardPile = cardRepository.findByGameIdAndDiscardedTrue(game.getId());
        Card currentTopCardOnDiscard = game.getCurrentTopCard();

        List<Card> cardsToBecomeNewDeck = new ArrayList<>();
        List<Card> cardsToUpdateInRepo = new ArrayList<>();

        for (Card card : discardPile) {
            if (currentTopCardOnDiscard != null && card.getId().equals(currentTopCardOnDiscard.getId())) {
                continue;
            }
            card.setDiscarded(false);
            card.setInDeck(true);
            card.setPlayerHoldingCard(null);
            cardsToBecomeNewDeck.add(card);
            cardsToUpdateInRepo.add(card);
        }

        if (!cardsToUpdateInRepo.isEmpty()) {
            cardRepository.saveAll(cardsToUpdateInRepo);
        }

        Collections.shuffle(cardsToBecomeNewDeck);
        logger.info("Reshuffled {} cards from discard pile back into the deck for game {}", cardsToBecomeNewDeck.size(), game.getId());
        return cardsToBecomeNewDeck;
    }

    private User determineNextPlayer(Game game, List<User> playersInOrder) {
        if (playersInOrder.isEmpty()) {
            throw new IllegalStateException("No players in game to determine next player for game ID: " + game.getId());
        }
        User effectiveCurrentPlayer = game.getCurrentPlayer();
        if (effectiveCurrentPlayer == null && !playersInOrder.isEmpty()){
            return game.isDirectionClockwise() ? playersInOrder.get(0) : playersInOrder.get(playersInOrder.size() -1);
        }

        int currentPlayerIndex = -1;
        for(int i=0; i<playersInOrder.size(); i++){
            if(playersInOrder.get(i).getId() == effectiveCurrentPlayer.getId()){
                currentPlayerIndex = i;
                break;
            }
        }

        if (currentPlayerIndex == -1) {
            logger.warn("Current player {} (ID: {}) not found in ordered player list for game {}. Defaulting to first player in list.",
                    effectiveCurrentPlayer.getUsername(), effectiveCurrentPlayer.getId(), game.getId());
            return playersInOrder.get(0);
        }

        int playerCount = playersInOrder.size();
        int nextPlayerIndex;
        if (game.isDirectionClockwise()) {
            nextPlayerIndex = (currentPlayerIndex + 1) % playerCount;
        } else {
            nextPlayerIndex = (currentPlayerIndex - 1 + playerCount) % playerCount;
        }
        return playersInOrder.get(nextPlayerIndex);
    }

    private static class GameWrapper extends Game {
        public GameWrapper(Game originalGame, User tempCurrentPlayer) {
            this.setPlayers(originalGame.getPlayers());
            this.setDirectionClockwise(originalGame.isDirectionClockwise());
            this.setCurrentPlayer(tempCurrentPlayer);
            this.setId(originalGame.getId());
        }
    }
}

class GameNotFoundException extends RuntimeException {
    public GameNotFoundException(String message) { super(message); }
}
class GameStateException extends RuntimeException {
    public GameStateException(String message) { super(message); }
}
class GameFullException extends RuntimeException {
    public GameFullException(String message) { super(message); }
}
class PlayerAlreadyInGameException extends RuntimeException {
    public PlayerAlreadyInGameException(String message) { super(message); }
}
class GameRuleException extends RuntimeException {
    public GameRuleException(String message) { super(message); }
}