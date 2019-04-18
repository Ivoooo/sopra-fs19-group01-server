package ch.uzh.ifi.seal.soprafs19.controller;
import ch.uzh.ifi.seal.soprafs19.entity.Field;
import ch.uzh.ifi.seal.soprafs19.entity.Player;
import ch.uzh.ifi.seal.soprafs19.repository.FieldRepository;
import ch.uzh.ifi.seal.soprafs19.service.PlayerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
public class AuxiliaryController {
    @Autowired
    private final PlayerService playerService;
    @Autowired
    private final FieldRepository fieldRepository;


    public AuxiliaryController(PlayerService playerService, FieldRepository fieldRepository){
        this.playerService = playerService;
        this.fieldRepository= fieldRepository;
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

    @RequestMapping(method = RequestMethod.GET, value = "/fields/{fieldId}")
    @ResponseStatus(HttpStatus.OK)
    @ResponseBody
    public Field getField(@PathVariable Long fieldId){
        return this.fieldRepository.findById(fieldId).get();
    }
}
