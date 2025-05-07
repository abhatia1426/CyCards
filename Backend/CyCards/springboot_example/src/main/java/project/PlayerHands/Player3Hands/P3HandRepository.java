package project.PlayerHands.Player3Hands;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface P3HandRepository extends JpaRepository<Player3Card, Long> {

    List<Player3Card> findByType(String type);

    List<Player3Card> findByColor(String color);

    List<Player3Card> findByValue(String value);

    List<Player3Card> findByTypeAndColor(String type, String color);

    List<Player3Card> findByTypeAndValue(String type, String value);

    List<Player3Card> findByColorAndValue(String color, String value);

    List<Player3Card> findByTypeAndColorAndValue(String type, String color, String value);

    @Query("SELECT COUNT(c) FROM Player3Card c WHERE c.type = :type")
    long countByType(@Param("type") String type);

    @Query("SELECT c FROM Card c WHERE c.type = 'WILD' AND c.color IS NULL")
    List<Player3Card> findAllWildCards();

}
