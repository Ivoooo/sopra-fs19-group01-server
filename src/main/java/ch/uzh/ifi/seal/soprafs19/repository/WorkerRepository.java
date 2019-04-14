package ch.uzh.ifi.seal.soprafs19.repository;
import ch.uzh.ifi.seal.soprafs19.entity.Player;
import ch.uzh.ifi.seal.soprafs19.entity.Worker;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository("workerRepository")
public interface WorkerRepository extends CrudRepository<Worker, Long> {
    Optional<Worker> findByPlayer(Player player);
}
