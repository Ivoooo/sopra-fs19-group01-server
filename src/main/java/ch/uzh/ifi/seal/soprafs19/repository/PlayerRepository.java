package ch.uzh.ifi.seal.soprafs19.repository;
import ch.uzh.ifi.seal.soprafs19.entity.Player;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository("playerRepository")
public interface PlayerRepository extends CrudRepository<Player, Long> {
    Optional<Player> findByToken(String token);
}
