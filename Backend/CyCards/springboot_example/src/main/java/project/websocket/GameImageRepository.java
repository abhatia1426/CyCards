package project.websocket;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface GameImageRepository extends JpaRepository<GameImage, Long> {

    List<GameImage> findByGameId(Long gameId);

    GameImage findById(long id);
}