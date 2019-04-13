package ch.uzh.ifi.seal.soprafs19.controller;
import ch.uzh.ifi.seal.soprafs19.constant.GameStatus;
import ch.uzh.ifi.seal.soprafs19.constant.GameType;
import ch.uzh.ifi.seal.soprafs19.constant.God;
import ch.uzh.ifi.seal.soprafs19.entity.Game;
import ch.uzh.ifi.seal.soprafs19.entity.Player;
import ch.uzh.ifi.seal.soprafs19.entity.User;
import ch.uzh.ifi.seal.soprafs19.repository.GameRepository;
import ch.uzh.ifi.seal.soprafs19.service.GameService;
import ch.uzh.ifi.seal.soprafs19.service.PlayerService;
import ch.uzh.ifi.seal.soprafs19.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;
import java.util.Optional;


@RestController
public class GameController {
    @Autowired
    private final GameService gameService;
    @Autowired
    private final UserService userService;
    @Autowired
    private final GameRepository gameRepository;

    GameController(GameService gameService, UserService userService, GameRepository gameRepository){
        this.gameService = gameService;
        this.userService = userService;
        this.gameRepository = gameRepository;
    }

    @RequestMapping(method = RequestMethod.GET, value = "/users/{userId}/games")
    @ResponseStatus(HttpStatus.OK)
    @ResponseBody
    Iterable<Game> checkChallenged(@PathVariable Long userId, @RequestBody Map token){
        return this.gameService.checkChallenged(userId,token.get("token").toString());
    }


    @RequestMapping(method = RequestMethod.DELETE, value = "/games/{gameId}")
    @ResponseStatus(HttpStatus.ACCEPTED)
    @ResponseBody
    void deleteGame(@PathVariable Long gameId, @RequestBody Map token){
        this.gameService.deleteGame(gameId, token.get("token").toString());
    }

    /**
     *
     * @param gameInfos Map with keys "ownerToken", "opponentToken" and "gameType"
     * @return created Game
     */
    @RequestMapping(method = RequestMethod.POST, value = "/games")
    @ResponseStatus(HttpStatus.CREATED)
    @ResponseBody
    public Game createGame(@RequestBody Map gameInfos){
        Game newGame = this.gameService.createGame(gameInfos.get("ownerToken").toString(), GameStatus.PENDING);
        if(gameInfos.get("gameType").equals("BASIC")){
            newGame.setGameType(GameType.BASIC);
        }else {newGame.setGameType(GameType.GODPOWER);}


        Optional<User> opponent = this.userService.getUserByToken(gameInfos.get("opponentToken").toString());
        if (opponent.isEmpty()){throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Opponent not found with given ID.");
        }

        newGame.setChallengedUser(opponent.get().getId());
        opponent.get().addGameToChallengedIn(newGame);
        this.gameRepository.save(newGame);
        return newGame;

        /*
        //create and add owner player
        newGame.addToPlayers(this.playerService.createPlayer(newGame.getOwner()));

        //create and add opponent player
        newGame.addToPlayers(this.playerService.createPlayer(this.userService.getUser(UserIdOpponent).get()));

        //create the Map

        // Basic game, set basic god for both players
        if(gameType.equals("basic")){
            newGame.getPlayers().forEach(player -> player.setGod(God.BASIC));
        }
        gameRepository.save(newGame); //TODO: Ask Alex if needed. When do i have to manually save on repo?*/
    }


    /**
     * @param heroInfos Map with keys "userToken" and "god"
     * @param userId Id of user
     * **/
    @RequestMapping(method = RequestMethod.PUT, value = "/games/{gameId}/hero")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @ResponseBody
    void selectHero(@PathVariable Long gameId,@RequestParam Long userId, @RequestBody Map heroInfos){
        Optional<Game> game = this.gameRepository.findById(gameId);
        if (game.isEmpty()){throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Game with given Id not found");}

        this.gameService.authenticate(userId, heroInfos.get("userToken").toString());

        Player player = game.get().getPlayerByToken(heroInfos.get("userToken").toString());
        player.setGod(God.valueOf(heroInfos.get("god").toString()));
    }

}