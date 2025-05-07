package project.PlayerHands.Player2Hands;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface P2HandRepository extends JpaRepository<Player2Card, Long> {

    List<Player2Card> findByType(String type);

    List<Player2Card> findByColor(String color);

    List<Player2Card> findByValue(String value);

    List<Player2Card> findByTypeAndColor(String type, String color);

    List<Player2Card> findByTypeAndValue(String type, String value);

    List<Player2Card> findByColorAndValue(String color, String value);

    List<Player2Card> findByTypeAndColorAndValue(String type, String color, String value);

    @Query("SELECT COUNT(c) FROM Player2Card c WHERE c.type = :type")
    long countByType(@Param("type") String type);

    @Query("SELECT c FROM Card c WHERE c.type = 'WILD' AND c.color IS NULL")
    List<Player2Card> findAllWildCards();

}
