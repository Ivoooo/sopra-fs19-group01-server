package ch.uzh.ifi.seal.soprafs19.controller;
import ch.uzh.ifi.seal.soprafs19.entity.*;
import ch.uzh.ifi.seal.soprafs19.repository.*;
import ch.uzh.ifi.seal.soprafs19.service.PlayerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

@RestController
public class AuxiliaryController {
    @Autowired
    private final PlayerService playerService;
    @Autowired
    private final FieldRepository fieldRepository;
    @Autowired
    private final GameRepository gameRepository;
    @Autowired
    private final WorkerRepository workerRepository;
    @Autowired
    private final BuildingRepository buildingRepository;
    @Autowired
    private final PlayerRepository playerRepository;
    @Autowired
    private final ActionCommandRepository actionCommandRepository;


    public AuxiliaryController(PlayerService playerService,ActionCommandRepository actionCommandRepository,PlayerRepository playerRepository,BuildingRepository buildingRepository,WorkerRepository workerRepository, FieldRepository fieldRepository, GameRepository gameRepository){
        this.playerService = playerService;
        this.fieldRepository= fieldRepository;
        this.gameRepository = gameRepository;
        this.workerRepository =workerRepository;
        this.buildingRepository =buildingRepository;
        this.playerRepository = playerRepository;
        this.actionCommandRepository = actionCommandRepository;
    }

    @RequestMapping(method = RequestMethod.GET, value = "/players/{playerId}/workers")
    @ResponseStatus(HttpStatus.OK)
    @ResponseBody
    public Iterable<Worker> getWorkers(@PathVariable Long playerId){
        return this.workerRepository.findAll();
    }


    @RequestMapping(method = RequestMethod.GET, value = "/fields/{fieldId}/buildings")
    @ResponseStatus(HttpStatus.OK)
    @ResponseBody
    public Iterable<Building> getBuildings(@PathVariable Long fieldId){

        return this.buildingRepository.findAll();
    }

    @RequestMapping(method = RequestMethod.GET, value = "/commands")
    @ResponseStatus(HttpStatus.OK)
    @ResponseBody
    public Iterable<ActionCommand> getAllCommands(){
        return this.actionCommandRepository.findAll();
    }

    @RequestMapping(method = RequestMethod.GET, value = "/players")
    @ResponseStatus(HttpStatus.OK)
    @ResponseBody
    public Iterable<Player> getAllPlayers(){
        return this.playerRepository.findAll();
    }


    /**
     * Auxiliary endpoint, will be deleted later.
     * @param userId User we want the player of
     */
    @RequestMapping(method = RequestMethod.GET, value = "/users/{userId}/players")
    @ResponseStatus(HttpStatus.OK)
    @ResponseBody
    public Player getPlayer(@PathVariable Long userId){
        return this.playerService.getPlayerById(userId).get();
    }

    @RequestMapping(method = RequestMethod.GET, value = "/fields/{gameId}")
    @ResponseStatus(HttpStatus.OK)
    @ResponseBody
    public Field getField(@PathVariable Long gameId){
        Field field = this.gameRepository.findById(gameId).get().getField();
        System.out.println("Field Object: " + field);
        System.out.println("field FIELD: "+ field.getField() );
        return field;

    }
}
