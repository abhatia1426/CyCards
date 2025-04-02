package project.Game;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CardRepository extends JpaRepository<Card, Long> {
    List<Card> findByColor(String color);
    List<Card> findByType(String type);
    List<Card> findByValue(String value);
    List<Card> findByInDeck(boolean inDeck);
    List<Card> findByInDiscard(boolean inDiscard);
    Optional<Card> findByTypeAndColorAndValue(String type, String color, String value);
}