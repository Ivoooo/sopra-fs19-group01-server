package ch.uzh.ifi.seal.soprafs19.repository;
import ch.uzh.ifi.seal.soprafs19.entity.Building;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;


@Repository("buildingRepository")
public interface BuildingRepository extends CrudRepository<Building, Long> {

}
