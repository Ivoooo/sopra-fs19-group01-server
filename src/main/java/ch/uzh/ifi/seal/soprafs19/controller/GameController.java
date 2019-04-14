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
import java.lang.*;


@RestController
public class GameController {
    @Autowired
    private final GameService gameService;
    @Autowired
    private final UserService userService;
    @Autowired
    private final GameRepository gameRepository;
    @Autowired
    private final PlayerService playerService;

    GameController(GameService gameService, UserService userService, GameRepository gameRepository, PlayerService playerService){
        this.gameService = gameService;
        this.userService = userService;
        this.gameRepository = gameRepository;
        this.playerService = playerService;
    }

    /**
     *
     * @param userId -
     * @param token Map with key "userToken"
     * @return Game if it exists, otherwise null
     */
    @RequestMapping(method = RequestMethod.GET, value = "/users/{userId}/games")
    @ResponseStatus(HttpStatus.OK)
    @ResponseBody
    public Game checkChallenged(@PathVariable Long userId, @RequestBody Map token){
        this.gameService.authenticate(userId, token.get("userToken").toString());
        User user = this.userService.getUser(userId).get();
        if(user.getChallengedInGame() != null){return this.gameRepository.findById(user.getChallengedInGame()).get();}
        else {return null;}
    }


    @RequestMapping(method = RequestMethod.DELETE, value = "/games/{gameId}/challenge")
    @ResponseStatus(HttpStatus.ACCEPTED)
    @ResponseBody
    public void deleteGame(@PathVariable Long gameId, @RequestParam String token){
        this.gameService.deleteGame(gameId, token);
    }


    /**
     * @param gameInfo Map with keys "userToken"
     * @param opponentId of challenged user
     * **/
    @RequestMapping(method = RequestMethod.PUT, value = "/games/{gameId}/challenge")
    @ResponseStatus(HttpStatus.ACCEPTED)
    @ResponseBody
    Game acceptChallenge(@RequestBody Map gameInfo, @RequestParam Long opponentId, @PathVariable Long gameId){
        System.out.println("##### check 1");
        //authentication
        this.gameService.authenticate(opponentId, gameInfo.get("userToken").toString());
        Game newGame = this.gameRepository.findById(gameId).get();

        System.out.println("##### check 2");
        //create and add owner Player
        Player ownerPlayer = this.playerService.createPlayer(this.userService.getUserByToken(newGame.getOwnerToken()).get());
        newGame.addToPlayers(ownerPlayer);

        System.out.println("##### check 3");
        // create and add opponent Player
        Player opponentPlayer = this.playerService.createPlayer(this.userService.getUser(opponentId).get());
        newGame.addToPlayers(opponentPlayer);

        System.out.println("##### check 4");
        // create field
        newGame.initializeField(this.gameService.createField());

        System.out.println("##### check 5");
        //for basic game, set for both players basic god
        if(newGame.getGameType().equals(GameType.BASIC)){
            newGame.getPlayers().forEach(player -> player.setGod(God.BASIC));
            gameRepository.save(newGame); //TODO Ask Alex if needed. When do I have to save on repo manually?
        }

        System.out.println("##### check 6");
        return newGame;
    }

    /**
     *
     * @param gameInfos Map with keys "ownerToken", "opponentToken" and "gameType"
     * @return created Game
     */
    @RequestMapping(method = RequestMethod.POST, value = "/games")
    @ResponseStatus(HttpStatus.CREATED)
    @ResponseBody
    public Game createGame(@RequestBody Map gameInfos, @RequestParam Long userId){
        this.gameService.authenticate(userId, gameInfos.get("ownerToken").toString());

        Game newGame = this.gameService.createGame(gameInfos.get("ownerToken").toString(), GameStatus.PENDING); //TODO: "legacy": owner of a game identified by token
        if(gameInfos.get("gameType").equals("BASIC")){
            newGame.setGameType(GameType.BASIC);
        }else {newGame.setGameType(GameType.GODPOWER);}


        Optional<User> opponent = this.userService.getUserByToken(gameInfos.get("opponentToken").toString());
        if (opponent.isEmpty()){throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Opponent not found with given ID.");
        }

        newGame.setChallengedUserId(opponent.get().getId());
        opponent.get().setChallengedInGame(newGame.getId());
        this.gameRepository.save(newGame);
        return newGame;
    }


    /**
     * @param heroInfos Map with keys "userToken" and "god"
     * @param playerId Id of user
     * **/
    @RequestMapping(method = RequestMethod.PUT, value = "/games/{gameId}/hero")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @ResponseBody
    public void selectHero(@PathVariable Long gameId,@RequestParam Long playerId, @RequestBody Map heroInfos){
        Optional<Game> game = this.gameRepository.findById(gameId);
        if (game.isEmpty()){throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Game with given Id not found");}

        this.gameService.authenticate(playerId, heroInfos.get("userToken").toString());

        Player player = game.get().getPlayerByToken(heroInfos.get("userToken").toString());
        player.setGod(God.valueOf(heroInfos.get("god").toString()));
    }


    /**
     *
     * @param gameId -
     * @param playerId -
     * @param setInfos Map with key "userToken", "x1", "y1", "x2", "y2"
     */
    @RequestMapping(method = RequestMethod.PUT, value = "/games/{gameId}/setWorkers")
    @ResponseStatus(HttpStatus.OK)
    @ResponseBody
    public void setWorkers(@PathVariable Long gameId, @RequestParam Long playerId, @RequestBody Map setInfos){
        this.gameService.authenticate(playerId, setInfos.get("userToken").toString());

        this.playerService.getPlayerById(playerId).get().getWorkerList().get(1).move(Integer.valueOf(setInfos.get("x1").toString()),Integer.valueOf(setInfos.get("y1").toString()));
        this.playerService.getPlayerById(playerId).get().getWorkerList().get(1).move(Integer.valueOf(setInfos.get("x2").toString()),Integer.valueOf(setInfos.get("y2").toString()));
        this.playerService.savePlayer(this.playerService.getPlayerById(playerId).get());
    }

}
