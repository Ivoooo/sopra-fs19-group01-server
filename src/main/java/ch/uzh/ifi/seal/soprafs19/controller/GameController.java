package ch.uzh.ifi.seal.soprafs19.controller;

import ch.uzh.ifi.seal.soprafs19.constant.GameStatus;
import ch.uzh.ifi.seal.soprafs19.constant.UserStatus;
import ch.uzh.ifi.seal.soprafs19.entity.Game;
import ch.uzh.ifi.seal.soprafs19.entity.User;
import ch.uzh.ifi.seal.soprafs19.entity.Player;
import ch.uzh.ifi.seal.soprafs19.service.GameService;
import ch.uzh.ifi.seal.soprafs19.service.UserService;
import ch.uzh.ifi.seal.soprafs19.service.PlayerService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.*;


@RestController
public class GameController {
    private final GameService gameService;
    private final UserService userService;
    private final PlayerService playerService;

    public GameController(GameService gameService, UserService userService, PlayerService playerService){
        this.gameService = gameService;
        this.userService = userService;
        this.playerService = playerService;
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

    // Map gameInfo: OpponentToken
    @PutMapping("/games/{gameId}/challenge")
    Game responseToChallenge(@RequestBody Map gameInfo, @RequestParam Long userId, @PathVariable Long gameId ){
        Optional<User> challengedUser = this.userService.findByToken(gameInfo.get("token").toString());
        if(challengedUser.get().getStatus()== UserStatus.OFFLINE)
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Challenged User is not available");

        else {
            Game newGame = this.gameService.getGameById(gameId);
            //create and add owner player
            Player ownerPlayer = this.playerService.createPlayer(newGame.getOwner());
            newGame.addToPlayers(ownerPlayer);

            //create and add opponent(challenged) player
            long UserIdOpponent = userId;
            Player opponentPlayer = this.playerService.createPlayer(this.userService.getUser(UserIdOpponent).get());
            newGame.addToPlayers(opponentPlayer);

            //set gameStatus to Running
            newGame.setStatus(GameStatus.RUNNING);

            return newGame;
        }

    }
}