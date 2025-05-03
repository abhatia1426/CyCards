package project.user;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface UserRepository extends JpaRepository<User, Integer> {
    User findByUsername(String username);
    User findByEmail(String email);
    User findById(int id);
    List<User> findTop5ByOrderByGamesWonDesc();
    int countByGamesWonGreaterThan(int gamesWon);

}
