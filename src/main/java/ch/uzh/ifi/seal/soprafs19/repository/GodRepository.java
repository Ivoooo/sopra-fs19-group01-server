package ch.uzh.ifi.seal.soprafs19.repository;
import ch.uzh.ifi.seal.soprafs19.constant.God;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

@Repository("godRepository")
public interface GodRepository extends CrudRepository<God, Long> {
}
