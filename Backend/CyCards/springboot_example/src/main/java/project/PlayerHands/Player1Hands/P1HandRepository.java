package project.PlayerHands.Player1Hands;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface P1HandRepository extends JpaRepository<Player1Card, Long> {

    List<Player1Card> findByType(String type);

    List<Player1Card> findByColor(String color);

    List<Player1Card> findByValue(String value);

    List<Player1Card> findByTypeAndColor(String type, String color);

    List<Player1Card> findByTypeAndValue(String type, String value);

    List<Player1Card> findByColorAndValue(String color, String value);

    List<Player1Card> findByTypeAndColorAndValue(String type, String color, String value);

    @Query("SELECT COUNT(c) FROM Player1Card c WHERE c.type = :type")
    long countByType(@Param("type") String type);

    @Query("SELECT c FROM Card c WHERE c.type = 'WILD' AND c.color IS NULL")
    List<Player1Card> findAllWildCards();

}
