package ch.uzh.ifi.seal.soprafs19.service;

import ch.uzh.ifi.seal.soprafs19.entity.*;
import ch.uzh.ifi.seal.soprafs19.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class RuleEngineService {
    private final GameRepository gameRepository;
    private final PlayerRepository playerRepository;
    private final UserRepository userRepository;
    private final FieldRepository fieldRepository;
    private final WorkerRepository workerRepository;

    @Autowired
    protected RuleEngineService(GameRepository gameRepository, PlayerRepository playerRepository, UserRepository userRepository, FieldRepository fieldRepository, WorkerRepository workerRepository) {
        this.gameRepository = gameRepository;
        this.playerRepository = playerRepository;
        this.userRepository = userRepository;
        this.fieldRepository = fieldRepository;
        this.workerRepository = workerRepository;
    }

    public List<Coordinate> getAllPossibleMoves(Long gameId, Long playerId) {

        Game game = this.gameRepository.findById(gameId).get();
        Optional<Field> field1 = this.fieldRepository.findById(game.getFieldId());

        if(field1.isEmpty()){throw new ResponseStatusException(HttpStatus.NOT_FOUND,"Field with id from Game not found. [getAllPossible()]");
        }
        Field field = field1.get();

        Player thePlayerRequestingMoves = this.playerRepository.findById(playerId).get();
        Worker selectedWorker = thePlayerRequestingMoves.getSelectedWorker();


        // History needed for Godpower mode
        //List<ActionCommand> actionHistory = game.getActionHistory();

        List<Coordinate> allMoves = selectedWorker.getNeighbouringSpacesAsIntArray();

        // remove all Neighbouring Buildings which are too high
        for(Coordinate coordinate : allMoves){
            if(field.getLevelOf(coordinate.getX(), coordinate.getY())  > field.getLevelOf(selectedWorker.getXPosition(),selectedWorker.getYPosition())){
                allMoves.remove(coordinate);
            }
        }

        return allMoves;


    }
}