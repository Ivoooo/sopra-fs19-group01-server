package ch.uzh.ifi.seal.soprafs19.repository;
import ch.uzh.ifi.seal.soprafs19.entity.ActionCommand;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

@Repository("actionCommandRepository")
public interface ActionCommandRepository extends CrudRepository<ActionCommand, Long> {
}
