package project.Lobby;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface LobbyRepository extends JpaRepository<Lobby, Long> {
    Lobby findByInvitationCode(String invitationCode);
    List<Lobby> findByCreatorId(String creatorId);
    List<Lobby> findByIsActiveTrue();
}