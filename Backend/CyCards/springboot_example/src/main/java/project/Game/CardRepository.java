package project.Game;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface CardRepository extends JpaRepository<Card, Long> {

    List<Card> findByType(String type);

    List<Card> findByColor(String color);

    List<Card> findByValue(String value);

    List<Card> findByTypeAndColor(String type, String color);

    List<Card> findByTypeAndValue(String type, String value);

    List<Card> findByColorAndValue(String color, String value);

    List<Card> findByTypeAndColorAndValue(String type, String color, String value);

    @Query("SELECT COUNT(c) FROM Card c WHERE c.type = :type")
    long countByType(@Param("type") String type);

    @Query("SELECT c FROM Card c WHERE c.type = 'WILD' AND c.color IS NULL")
    List<Card> findAllWildCards();
}
