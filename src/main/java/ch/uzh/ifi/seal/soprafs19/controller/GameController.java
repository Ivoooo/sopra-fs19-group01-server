package ch.uzh.ifi.seal.soprafs19.controller;
import ch.uzh.ifi.seal.soprafs19.constant.GameStatus;
import ch.uzh.ifi.seal.soprafs19.constant.GameType;
import ch.uzh.ifi.seal.soprafs19.constant.God;
import ch.uzh.ifi.seal.soprafs19.entity.*;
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

    /*
     * @param token Map with key "userToken"
     * @return Game if it exists, otherwise null
     */
    /*@RequestMapping(method = RequestMethod.GET, value = "/users/{userId}/games")
    @ResponseStatus(HttpStatus.OK)
    @ResponseBody
    public Game checkChallenger(@PathVariable Long userId, @RequestParam("token") String token){
        this.gameService.authenticate(userId, token);
        User user = this.userService.getUser(userId).get();
        for (Game game:this.gameRepository.findAll()){
            if(game.getOwnerToken().equals(user.getToken())){
                return game;
            }
        }
        return null;
    }
*/


    /*@RequestMapping(method = RequestMethod.GET, value = "/users/{userId}/games")
    @ResponseStatus(HttpStatus.OK)
    @ResponseBody
    public Game checkChallenged(@PathVariable Long userId, @RequestParam("token") String token){
        //this.gameService.authenticate(userId, token);
        User user = this.userService.getUser(userId).get();

        if(user.getChallengedInGame() != null){
            Game game = this.gameRepository.findById(user.getChallengedInGame()).get();

            return game;}
        else {return null;}
    }*/

    @RequestMapping(method = RequestMethod.GET, value = "/games/{gameId}")
    @ResponseStatus(HttpStatus.OK)
    @ResponseBody
    Game getGame(@PathVariable("gameId") Long gameId){
        Optional<Game> askedGame = this.gameRepository.findById(gameId);

        if(askedGame.isEmpty()){throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Cannot find the game with gameId "+gameId+" [getGame()]");}
        else{return askedGame.get();}
    }

    @RequestMapping(method = RequestMethod.GET, value = "/games")
    @ResponseStatus(HttpStatus.OK)
    @ResponseBody
    Iterable<Game> getAllGames(){
        return this.gameRepository.findAll();
    }

    /**
     * @param gameInfo Map with keys "opponentToken"
     * **/
    @RequestMapping(method = RequestMethod.PUT, value = "/games/{gameId}/challenges/{userId}/{opponentId}")
    @ResponseStatus(HttpStatus.ACCEPTED)
    @ResponseBody
    Game acceptChallenge(@RequestBody Map gameInfo, @PathVariable Long opponentId, @PathVariable Long userId, @PathVariable Long gameId){
        //authentication
        this.gameService.authenticate(opponentId, gameInfo.get("opponentToken").toString());

        Optional<Game> newGame = this.gameRepository.findById(gameId);

        if(newGame.isEmpty()){throw new ResponseStatusException(HttpStatus.NOT_FOUND, "game with given Id not found. [acceptChallenge()]");}

        //create and add owner Player
        Optional<User> owner = this.userService.getUserByToken(newGame.get().getOwnerToken());
        if(owner.isEmpty()){throw new ResponseStatusException(HttpStatus.NOT_FOUND, "owner via newGame token not found. [acceptChallenge()]");}

        Player player1 = this.playerService.createPlayer(owner.get());
        player1.setGameId(newGame.get().getId());
        this.playerService.initiateWorkers(player1);
        this.playerService.savePlayer(player1);

        // create and add opponent Player
        Player player2 = this.playerService.createPlayer(this.userService.getUser(opponentId).get());
        player2.setGameId(newGame.get().getId());
        this.playerService.initiateWorkers(player2);
        this.playerService.savePlayer(player2);

        ArrayList<Player> players = new ArrayList<>();
        players.add(player1);players.add(player2);
        newGame.get().setPlayers(players);
        this.gameRepository.save(newGame.get());

        // create field
        this.gameService.createField(newGame.get());


        //for basic game, set for both players basic god
        if(newGame.get().getGameType().equals(GameType.BASIC)){
            player1.setGod(God.BASIC);
            player2.setGod(God.BASIC);

            playerService.savePlayer(player1);
            playerService.savePlayer(player1);
        }

        //game has started
        newGame.get().setStatus(GameStatus.RUNNING);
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
        Optional<Game> game = this.gameRepository.findById(gameId);
        if(game.isEmpty()){throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Game with given Id not found. [abandonGame()]");}

        if(game.get().getStatus().equals(GameStatus.RUNNING)){
            // trying to delete Game with GameStatus.DELETED
            if(this.gameRepository.findById(gameId).get().getStatus().equals(GameStatus.DELETED)){throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "This game is already deleted [abandonGame()]");}
            this.gameService.abandonGame(gameId);
        }
        if(game.get().getStatus().equals(GameStatus.PENDING)) {
            //TODO: don't we have to authenticate the opponent?
            Long opponentId = game.get().getChallengedUserId();
            this.gameService.authenticate(opponentId, deleteInfos.get("userToken").toString());

            // When Game challenge is rejected, challengedUser is no longer blocked for challenges
            Optional<User> opponent = this.userService.getUser(opponentId);
            if (opponent.isEmpty()) {
                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Opponent with given Id not found. [deleteGame()]");
            }
            this.gameService.deleteGameChallenge(gameId);
            opponent.get().setChallengedInGame(null);
            this.userService.saveUser(opponent.get());
        }else {throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Game to be deleted neither RUNNING nor PENDING.[deleteGame()]. status" + game.get().getStatus());}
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

        Game newGame = this.gameService.createGame(gameInfos.get("ownerToken").toString(), GameStatus.PENDING);
        if(gameInfos.get("gameType").equals("BASIC")){
            newGame.setGameType(GameType.BASIC);
        }else {newGame.setGameType(GameType.GODPOWER);}

        Optional<User> owner = this.userService.getUser(userId);
        Optional<User> opponent = this.userService.getUserByToken(gameInfos.get("opponentToken").toString());
        if (opponent.isEmpty()){throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Opponent not found with given ID.");
        }

        newGame.setChallengedUserId(opponent.get().getId());
        opponent.get().setChallengedInGame(newGame.getId());
        this.gameRepository.save(newGame);
        return newGame;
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
    @RequestMapping(method = RequestMethod.PUT, value = "/games/{gameId}/gods")
    @ResponseStatus(HttpStatus.OK)
    @ResponseBody
    public void selectHero(@PathVariable Long gameId,@RequestParam("playerId") Long playerId, @RequestBody Map heroInfos){
        Optional<Game> game = this.gameRepository.findById(gameId);
        if (game.isEmpty()){throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Game with given Id not found");}

        this.gameService.authenticate(playerId, heroInfos.get("userToken").toString());

        Player player = this.gameService.findPlayerByToken(heroInfos.get("userToken").toString());
            player.setGod(God.valueOf(heroInfos.get("god").toString()));
    }

    /**
     * @param getMoveInfo Map with keys "playerToken"
     */
    @RequestMapping(method = RequestMethod.GET, value = "/games/{gameId}/moves")
    @ResponseStatus(HttpStatus.OK)
    @ResponseBody
    List<Coordinate> getAllPossibleMoves(@PathVariable("gameId") Long gameId, @RequestParam("playerId") Long playerId, @RequestBody Map getMoveInfo){
        this.gameService.authenticate(playerId, getMoveInfo.get("playerToken").toString());

        if(this.gameRepository.findById(gameId).isEmpty()){throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Game with given gameId was not found.[getAllPossibleMoves()]");}

        return this.ruleEngineService.getAllPossibleMoves(gameId, playerId);

    }



    /**
     * @param setInfo Map with keys "playerToken", "originX", "originy", "destinationX","destinationY"
     */
    @RequestMapping(method = RequestMethod.PUT, value = "/games/{gameId}/moves")
    @ResponseStatus(HttpStatus.OK)
    @ResponseBody
    Field setMove(@PathVariable Long gameId,@RequestParam Long playerId, @RequestParam Integer originX, @RequestParam Integer originY, @RequestParam Integer destinationX, @RequestParam Integer destinationY ,@RequestBody Map setInfo){
    this.gameService.authenticate(playerId, setInfo.get("playerToken").toString());

    Optional<Player> player = this.playerService.getPlayerById(playerId);
    if(player.isEmpty()){throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Player with given Id not found");}

    Game game = this.gameRepository.findById(gameId).get();
    Move move = player.get().createMoveObject(destinationX,destinationY,originX, originY);

    List<ActionCommand> updatedList = game.getActionHistory();
    if(updatedList == null){
        List<ActionCommand> temporary = new ArrayList<>();
        temporary.add(move);
        game.setActionHistory(temporary);
    }else {
        updatedList.add(move);
        game.setActionHistory(updatedList);}

    gameRepository.save(game);
    return game.getField();

    }

}

