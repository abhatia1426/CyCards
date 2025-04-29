package project.DiscardPile;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;


public interface DiscardPileRepository extends JpaRepository<DiscardPile, Long> {
    List<DiscardPile> findByGameId(Long gameId);
}