package project.PlayerHands;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface HandsRepository extends JpaRepository<PlayerCard, Long> {

    List<PlayerCard> findByType(String type);

    List<PlayerCard> findByColor(String color);

    List<PlayerCard> findByValue(String value);

    List<PlayerCard> findByTypeAndColor(String type, String color);

    List<PlayerCard> findByTypeAndValue(String type, String value);

    List<PlayerCard> findByColorAndValue(String color, String value);

    List<PlayerCard> findByTypeAndColorAndValue(String type, String color, String value);

    @Query("SELECT COUNT(c) FROM Card c WHERE c.type = :type")
    long countByType(@Param("type") String type);

    @Query("SELECT c FROM Card c WHERE c.type = 'WILD' AND c.color IS NULL")
    List<PlayerCard> findAllWildCards();

}
