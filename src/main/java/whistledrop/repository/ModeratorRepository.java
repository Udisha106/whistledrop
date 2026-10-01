package whistledrop.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import whistledrop.model.Moderator;

import java.util.Optional;
import java.util.UUID;

public interface ModeratorRepository extends JpaRepository<Moderator, UUID> {

    Optional<Moderator> findByEmail(String email);
}