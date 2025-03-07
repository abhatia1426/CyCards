package GameDealing;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import jakarta.transaction.Transactional;
import java.util.List;

@Repository
public interface UserDeckRepository extends JpaRepository<UserDeck, Long> {
    List<UserDeck> findByUserNumber(int userNumber);

    @Transactional
    void deleteByUserNumber(int userNumber);
}