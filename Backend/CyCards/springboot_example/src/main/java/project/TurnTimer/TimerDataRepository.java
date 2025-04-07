package project.TurnTimer;

import org.springframework.data.jpa.repository.JpaRepository;

public interface TimerDataRepository extends JpaRepository<TimerData, Long> {
    boolean existsByEmail(String email);
    boolean existsByUsername(String username);
}