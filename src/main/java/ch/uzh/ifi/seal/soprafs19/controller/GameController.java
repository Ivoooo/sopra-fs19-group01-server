package ch.uzh.ifi.seal.soprafs19.controller;

import ch.uzh.ifi.seal.soprafs19.entity.Game;
import ch.uzh.ifi.seal.soprafs19.service.GameService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
public class GameController {
    private final GameService gameService;

    public GameController(GameService gameService){
        this.gameService = gameService;
    }

    @GetMapping("/games")
    @ResponseStatus(HttpStatus.OK)
    private Iterable<Game> getAllGames(){
        return this.gameService.getAllGames();
    }

    @RequestMapping(method = RequestMethod.DELETE, value = "/games/{gameId}")
    @ResponseStatus(HttpStatus.ACCEPTED)
    private void deleteGame(@PathVariable Long gameId){
        this.gameService.deleteGame(gameId);
    }

    @RequestMapping(method = RequestMethod.POST, value = "/games")
    @ResponseStatus(HttpStatus.CREATED)
    private Game createGame(@RequestBody Game game){
        return this.gameService.createGame(game.getName(), game.getOwner(),game.getPlayers(), game.getStatus());
    }


}
