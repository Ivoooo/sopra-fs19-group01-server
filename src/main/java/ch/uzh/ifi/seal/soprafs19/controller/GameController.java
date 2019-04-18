package ch.uzh.ifi.seal.soprafs19.controller;
import ch.uzh.ifi.seal.soprafs19.constant.GameStatus;
import ch.uzh.ifi.seal.soprafs19.constant.GameType;
import ch.uzh.ifi.seal.soprafs19.constant.God;
import ch.uzh.ifi.seal.soprafs19.entity.Coordinate;
import ch.uzh.ifi.seal.soprafs19.entity.Game;
import ch.uzh.ifi.seal.soprafs19.entity.Player;
import ch.uzh.ifi.seal.soprafs19.entity.User;
import ch.uzh.ifi.seal.soprafs19.repository.BuildingRepository;
import ch.uzh.ifi.seal.soprafs19.repository.GameRepository;
import ch.uzh.ifi.seal.soprafs19.service.GameService;
import ch.uzh.ifi.seal.soprafs19.service.PlayerService;
import ch.uzh.ifi.seal.soprafs19.service.RuleEngineService;
import ch.uzh.ifi.seal.soprafs19.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.util.*;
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
    @Autowired
    private final RuleEngineService ruleEngineService;
    @Autowired
    private final BuildingRepository buildingRepository;

    GameController(GameService gameService, UserService userService, GameRepository gameRepository, PlayerService playerService, RuleEngineService ruleEngineService, BuildingRepository buildingRepository){
        this.gameService = gameService;
        this.userService = userService;
        this.gameRepository = gameRepository;
        this.playerService = playerService;
        this.ruleEngineService = ruleEngineService;
        this.buildingRepository = buildingRepository;
    }

    /**
     * @param token Map with key "userToken"
     * @return Game if it exists, otherwise null
     */
    @RequestMapping(method = RequestMethod.GET, value = "/users/{userId}/games")
    @ResponseStatus(HttpStatus.OK)
    @ResponseBody
    public Game checkChallenged(@PathVariable Long userId, @RequestParam("token") String token){
        this.gameService.authenticate(userId, token);
        User user = this.userService.getUser(userId).get();

        if(user.getChallengedInGame() != null){
            Game game = this.gameRepository.findById(user.getChallengedInGame()).get();

            return game;}
        else {return null;}
    }

    /**
     *
     * @param gameId -
     * @param userId -
     * @param opponentId -
     * @param token Map with key "opponentToken"
     */
    @RequestMapping(method = RequestMethod.DELETE, value = "/games/{gameId}/challenge/{userId}/{opponentId}")
    @ResponseStatus(HttpStatus.ACCEPTED)
    @ResponseBody
    public void declineGameChallenge(@PathVariable("gameId") Long gameId, @PathVariable Long userId, @PathVariable Long opponentId, @RequestBody Map token){
        //this.gameService.authenticate(opponentId, token.get("opponentToken").toString());
        // When Game challenge is rejected, challengedUser is no longer blocked for challenges
        Optional<User> opponent = this.userService.getUser(opponentId);

        if(opponent.isEmpty()){throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Opponent with given Id not found. [deleteGame()]");}

        this.gameService.deleteGameChallenge(gameId);
        opponent.get().setChallengedInGame(null);
        this.userService.saveUser(opponent.get());
    }


    /**
     * @param gameInfo Map with keys "opponentToken"
     * **/
    @RequestMapping(method = RequestMethod.PUT, value = "/games/{gameId}/challenge/{opponentId}")
    @ResponseStatus(HttpStatus.ACCEPTED)
    @ResponseBody
    Game acceptChallenge(@RequestBody Map gameInfo, @PathVariable Long opponentId, @PathVariable Long gameId){
        System.out.println("######### Stage 1");

        //authentication
        //this.gameService.authenticate(opponentId, gameInfo.get("opponentToken").toString());
        System.out.println("######### Stage 2: Authentication completed.");


        Optional<Game> newGame = this.gameRepository.findById(gameId);

        if(newGame.isEmpty()){throw new ResponseStatusException(HttpStatus.NOT_FOUND, "game with given Id not found. [acceptChallenge()]");}
        System.out.println("######### Stage 3: Game exists.");


        //create and add owner Player
        Optional<User> owner = this.userService.getUserByToken(newGame.get().getOwnerToken());
        if(owner.isEmpty()){throw new ResponseStatusException(HttpStatus.NOT_FOUND, "owner via newGame token not found. [acceptChallenge()]");}

        Player player1 = this.playerService.createPlayer(owner.get());
        System.out.println("########### Owner 1 Id: " + owner.get().getId());
        System.out.println("########### Player 1 Id: " + player1.getId());
        System.out.println("########### Game Liste players: " + newGame.get().getPlayerIds());
        System.out.println("########### Player Object: " + player1);


        //newGame.get().addToPlayers(player1.getId());
        player1.setGameId(newGame.get().getId());
        //this.gameRepository.save(newGame.get());
        this.playerService.savePlayer(player1);
        System.out.println("######### Stage 5: First player created.");

        // create and add opponent Player
        Player player2 = this.playerService.createPlayer(this.userService.getUser(opponentId).get());
        ArrayList<Long> playerIds = new ArrayList<>();

        playerIds.add(player1.getId());playerIds.add(player2.getId());
        newGame.get().setPlayers(playerIds);
        player2.setGameId(newGame.get().getId());
        this.gameRepository.save(newGame.get());
        this.playerService.savePlayer(player2);
        System.out.println("######### Stage 6: Second player created.");

        // create field
        this.gameService.createField(gameId);
        System.out.println("######### Stage 7: Field created.");

        //for basic game, set for both players basic god
        if(newGame.get().getGameType().equals(GameType.BASIC)){
            player1.setGod(God.BASIC);
            player2.setGod(God.BASIC);

            playerService.savePlayer(player1);
            playerService.savePlayer(player1); //TODO Ask Alex if needed. When do I have to save on repo manually?
        }

        //game has started
        newGame.get().setStatus(GameStatus.RUNNING);
        System.out.println("######### Stage 8: Back in GameController.");

        this.gameRepository.save(newGame.get());

        return this.gameRepository.findById(newGame.get().getId()).get();
    }

    /**
     * @param deleteInfos Map with key "userToken"
     */
    @RequestMapping(method = RequestMethod.DELETE, value = "/games/{gameId}")
    @ResponseStatus(HttpStatus.OK)
    @ResponseBody
    void abandonGame(@PathVariable("gameId") Long gameId, @RequestParam("userId") Long userId, @RequestBody Map deleteInfos){
        this.gameService.authenticate(userId, deleteInfos.get("userToken").toString());

        this.gameRepository.findById(gameId).orElseThrow(()-> new ResponseStatusException(HttpStatus.NOT_FOUND, "Game with given Id not found."));

        this.gameService.abandonGame(gameId);
    }


    /**
     * @param gameInfos Map with keys "ownerToken", "opponentToken" and "gameType"
     * @return created Game
     */
    @RequestMapping(method = RequestMethod.POST, value = "/games")
    @ResponseStatus(HttpStatus.CREATED)
    @ResponseBody
    public Game createGame(@RequestBody Map gameInfos, @RequestParam("userId") Long userId){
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
     * Auxiliary endpoint, will be deleted later.
     * @param userId User we want the player of
     */
    @RequestMapping(method = RequestMethod.GET, value = "/users/{userId}/player")
    @ResponseStatus(HttpStatus.OK)
    @ResponseBody
    public Player getPlayer(@PathVariable Long userId){
        return this.playerService.getPlayerById(userId).get();
    }

    /**
     * @param setInfos Map with key "userToken", "x1", "y1", "x2", "y2"
     */
    @RequestMapping(method = RequestMethod.PUT, value = "/games/{gameId}/setWorkers")
    @ResponseStatus(HttpStatus.OK)
    @ResponseBody
    public void setWorkers(@PathVariable("gameId") Long gameId, @RequestParam("playerId") Long playerId, @RequestBody Map setInfos){
        this.gameService.authenticate(playerId, setInfos.get("userToken").toString());

        this.playerService.getPlayerById(playerId).get().getWorkerList().get(1).move(Integer.valueOf(setInfos.get("x1").toString()),Integer.valueOf(setInfos.get("y1").toString()));
        this.playerService.getPlayerById(playerId).get().getWorkerList().get(1).move(Integer.valueOf(setInfos.get("x2").toString()),Integer.valueOf(setInfos.get("y2").toString()));
        this.playerService.savePlayer(this.playerService.getPlayerById(playerId).get());
    }

    /**
     * @param heroInfos Map with keys "userToken" and "god"
     * **/
    @RequestMapping(method = RequestMethod.PUT, value = "/games/{gameId}/god")
    @ResponseStatus(HttpStatus.OK)
    @ResponseBody
    public void selectHero(@PathVariable("gameId") Long gameId,@RequestParam("playerId") Long playerId, @RequestBody Map heroInfos){
        Optional<Game> game = this.gameRepository.findById(gameId);
        if (game.isEmpty()){throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Game with given Id not found");}

        this.gameService.authenticate(playerId, heroInfos.get("userToken").toString());

        Player player = this.gameService.findPlayerByToken(heroInfos.get("userToken").toString());
        player.setGod(God.valueOf(heroInfos.get("god").toString()));
    }

    /**
     * @param getMoveInfo Map with keys "playerToken"
     */
    @RequestMapping(method = RequestMethod.GET, value = "/games/{gameId}/move")
    @ResponseStatus(HttpStatus.OK)
    @ResponseBody
    List<Coordinate> getAllPossibleMoves(@PathVariable("gameId") Long gameId, @RequestParam("playerId") Long playerId, @RequestBody Map getMoveInfo){
        this.gameService.authenticate(playerId, getMoveInfo.get("playerToken").toString());

        if(this.gameRepository.findById(gameId).isEmpty()){throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Game with given gameId was not found.[getAllPossibleMoves()]");}

        return this.ruleEngineService.getAllPossibleMoves(gameId, playerId);

    }

    @RequestMapping(method = RequestMethod.GET, value = "/games/{gameId}")
    @ResponseStatus(HttpStatus.ACCEPTED)
    @ResponseBody
    Game getGame(@PathVariable("gameId") Long gameId){
        return this.gameRepository.findById(gameId).get();
    }
}

