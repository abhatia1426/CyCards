package project.PlayerHands.Player4Hands;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface P4HandRepository extends JpaRepository<Player4Card, Long> {

    List<Player4Card> findByType(String type);

    List<Player4Card> findByColor(String color);

    List<Player4Card> findByValue(String value);

    List<Player4Card> findByTypeAndColor(String type, String color);

    List<Player4Card> findByTypeAndValue(String type, String value);

    List<Player4Card> findByColorAndValue(String color, String value);

    List<Player4Card> findByTypeAndColorAndValue(String type, String color, String value);

    @Query("SELECT COUNT(c) FROM Player4Card c WHERE c.type = :type")
    long countByType(@Param("type") String type);

    @Query("SELECT c FROM Card c WHERE c.type = 'WILD' AND c.color IS NULL")
    List<Player4Card> findAllWildCards();

}
