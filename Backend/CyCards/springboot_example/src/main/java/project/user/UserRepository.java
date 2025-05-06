package project.user;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional; // Optional: Add import for clarity if you use Optional types in other custom queries

public interface UserRepository extends JpaRepository<User, Integer> {
    User findByUsername(String username);
    User findByEmail(String email);
    List<User> findTop5ByOrderByGamesWonDesc();
    int countByGamesWonGreaterThan(int gamesWon);

}