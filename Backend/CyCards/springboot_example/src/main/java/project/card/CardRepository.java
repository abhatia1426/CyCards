package project.card;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import project.user.User; // <<<< ADD THIS IMPORT

import java.util.List;

@Repository
public interface CardRepository extends JpaRepository<Card, Long> {

    List<Card> findByType(CardType type);
    List<Card> findByColor(CardColor color);
    List<Card> findByValue(String value);
    List<Card> findByTypeAndColor(CardType type, CardColor color);
    List<Card> findByTypeAndValue(CardType type, String value);
    List<Card> findByColorAndValue(CardColor color, String value);
    List<Card> findByTypeAndColorAndValue(CardType type, CardColor color, String value);

    List<Card> findByGameIdAndDiscardedTrue(Long gameId);
    List<Card> findByGameIdAndInDeckTrue(Long gameId);

    // You can keep this or remove it if the new method below is preferred for finding player hands
    @Query("SELECT c FROM Card c WHERE c.gameId = :gameId AND c.discarded = false AND c.inDeck = false AND c.playerHoldingCard IS NOT NULL")
    List<Card> findCardsInPlayerHandsByGameId(@Param("gameId") Long gameId); // Renamed for clarity

    @Query("SELECT COUNT(c) FROM Card c WHERE c.type = :type")
    long countByType(@Param("type") CardType type);

    @Query("SELECT c FROM Card c WHERE c.type = 'WILD' OR c.type = 'WILD_DRAW_FOUR'")
    List<Card> findAllWildCards();

    List<Card> findByGameIdOrderByIdDesc(@Param("gameId") Long gameId); // Changed from findByGameIdOrderByIdDesc

    @Query("SELECT c FROM Card c WHERE c.gameId = :gameId AND c.discarded = true ORDER BY c.id DESC")
    List<Card> findDiscardPileByGameId(@Param("gameId") Long gameId);

    @Query("SELECT COUNT(c) FROM Card c WHERE c.gameId = :gameId AND c.inDeck = true")
    long countRemainingCardsInDeck(@Param("gameId") Long gameId);

    // Consider if this should return Optional<Card> or Card directly and handle null
    @Query("SELECT c FROM Card c WHERE c.gameId = :gameId AND c.discarded = true ORDER BY c.id DESC LIMIT 1")
    List<Card> findTopDiscardedCard(@Param("gameId") Long gameId); // Returns a list, might want just one

    List<Card> findByGameIdAndPlayerHoldingCard(Long gameId, User playerHoldingCard);
}