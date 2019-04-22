package ch.uzh.ifi.seal.soprafs19.repository;
import ch.uzh.ifi.seal.soprafs19.entity.Worker;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

@Repository("workerRepository")
public interface WorkerRepository extends CrudRepository<Worker, Long> {

}
