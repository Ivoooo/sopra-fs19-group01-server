package ch.uzh.ifi.seal.soprafs19.controller;
import ch.uzh.ifi.seal.soprafs19.constant.BASICGOD;
import ch.uzh.ifi.seal.soprafs19.constant.GameStatus;
import ch.uzh.ifi.seal.soprafs19.constant.GameType;
import ch.uzh.ifi.seal.soprafs19.constant.God;
import ch.uzh.ifi.seal.soprafs19.entity.*;
import ch.uzh.ifi.seal.soprafs19.repository.GameRepository;
import ch.uzh.ifi.seal.soprafs19.service.GameService;
import ch.uzh.ifi.seal.soprafs19.service.PlayerService;
import ch.uzh.ifi.seal.soprafs19.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Repository;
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


    GameController(GameService gameService, UserService userService, GameRepository gameRepository, PlayerService playerService){
        this.gameService = gameService;
        this.userService = userService;
        this.gameRepository = gameRepository;
        this.playerService = playerService;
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
        else{System.out.println("############!!!Playerslist size is: " + askedGame.get().getPlayers().size());
            return askedGame.get();}
    }


    @RequestMapping(method = RequestMethod.GET, value = "/games")
    @ResponseStatus(HttpStatus.OK)
    @ResponseBody
    Iterable<Game> getAllGames(){
        return this.gameRepository.findAll();
    }



    @RequestMapping(method = RequestMethod.POST, value = "/games/{gameId}")
    @ResponseStatus(HttpStatus.ACCEPTED)
    @ResponseBody
    Game acceptChallenge(@RequestParam Long opponentId, @PathVariable Long gameId){
        //authentication
        //this.gameService.authenticate(opponentId, gameInfo.get("opponentToken").toString());

        Optional<Game> newGame = this.gameRepository.findById(gameId);

        if(newGame.isEmpty()){throw new ResponseStatusException(HttpStatus.NOT_FOUND, "game with given Id not found. [acceptChallenge()]");}

        //create and add owner Player
        Optional<User> owner = this.userService.getUserByToken(newGame.get().getOwnerToken());
        if(owner.isEmpty()){throw new ResponseStatusException(HttpStatus.NOT_FOUND, "owner via newGame token not found. [acceptChallenge()]");}
        System.out.println("##### 1. Game Playerlist size: " + this.gameRepository.findById(gameId).get().getPlayers().size());

        this.playerService.createPlayer(owner.get());
        //God god = this.playerService.createGod(newGame.get().getGameType());
        System.out.println("##### 2. Game Playerlist size: " + this.gameRepository.findById(gameId).get().getPlayers().size());
        //player1.setGod(god);
        //god.setPlayer(player1);
        this.gameService.addPlayerToGame(gameId, owner.get().getId()); System.out.println("##### 3. Game Playerlist size: " + this.gameRepository.findById(gameId).get().getPlayers().size());

        this.playerService.initiateWorkers(owner.get().getId()); System.out.println("##### 4. Game Playerlist size: " + this.gameRepository.findById(gameId).get().getPlayers().size());

        //this.playerService.savePlayerAndWorker(owner.get().getId()); System.out.println("##### 5. Game Playerlist size: " + this.gameRepository.findById(gameId).get().getPlayers().size());

        //this.playerService.saveGod(god);


        // create and add opponent Player
        this.playerService.createPlayer(this.userService.getUser(opponentId).get());
        this.gameService.addPlayerToGame(gameId,opponentId);System.out.println("##### 7. Game Playerlist size: " + this.gameRepository.findById(gameId).get().getPlayers().size());

        this.playerService.initiateWorkers(opponentId);System.out.println("##### 8. Game Playerlist size: " + this.gameRepository.findById(gameId).get().getPlayers().size());

        //this.playerService.savePlayerAndWorkers(opponentId);System.out.println("##### 9. Game Playerlist size: " + this.gameRepository.findById(gameId).get().getPlayers().size());



        /*ArrayList<Player> players = new ArrayList<>();
        players.add(player1);players.add(player2);
        newGame.get().setPlayers(players);
        this.gameRepository.save(newGame.get());*/

        // create field
        this.gameService.createField(newGame.get());

        //game has started
        newGame.get().setStatus(GameStatus.RUNNING);
        this.gameRepository.save(newGame.get());
        System.out.println("##### 12. Game Playerlist size: " + this.gameRepository.findById(gameId).get().getPlayers().size());
        return this.gameRepository.findById(gameId).get();
    }



    @RequestMapping(method = RequestMethod.DELETE, value = "/games/{gameId}")
    @ResponseStatus(HttpStatus.OK)
    @ResponseBody
    void abandonGame(@PathVariable("gameId") Long gameId, @RequestParam("userId") Long userId, @RequestParam String userToken){
        this.gameService.authenticate(userId, userToken);
        Optional<Game> game = this.gameRepository.findById(gameId);
        if(game.isEmpty()){throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Game with given Id not found. [abandonGame()]");}

        if(game.get().getStatus().equals(GameStatus.RUNNING)){
            // trying to delete Game with GameStatus.DELETED
            if(this.gameRepository.findById(gameId).get().getStatus().equals(GameStatus.DELETED)){throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "This game is already deleted [abandonGame()]");}
            this.gameService.abandonGame(gameId);
        }
        if(game.get().getStatus().equals(GameStatus.PENDING)) {
            Long opponentId = game.get().getChallengedUserId();
            if(!opponentId.equals(userId)){
                throw new ResponseStatusException(HttpStatus.CONFLICT,"Game challenge is not declined by opponent. Opponent ID: "+opponentId+", requestor ID: "+userId);
            }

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
     * @param gameInfos Map with keys "ownerToken" and "gameType"
     * @return created Game
     */
    @RequestMapping(method = RequestMethod.POST, value = "/games")
    @ResponseStatus(HttpStatus.CREATED)
    @ResponseBody
    public Game createGame(@RequestBody Map gameInfos, @RequestParam("userId") Long userId, @RequestParam Long opponentId){
        this.gameService.authenticate(userId, gameInfos.get("ownerToken").toString());

        Game newGame = this.gameService.createGame(gameInfos.get("ownerToken").toString(), GameStatus.PENDING);
        if(gameInfos.get("gameType").equals("BASIC")){
            newGame.setGameType(GameType.BASIC);
        }else {newGame.setGameType(GameType.GODPOWER);}

        Optional<User> owner = this.userService.getUser(userId);
        Optional<User> opponent = this.userService.getUser(opponentId);
        if (opponent.isEmpty()){throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Opponent not found with given ID.");
        }

        newGame.setChallengedUserId(opponent.get().getId());
        opponent.get().setChallengedInGame(newGame.getId());
        this.userService.saveUser(opponent.get());
        this.gameRepository.save(newGame);
        return newGame;
    }


    @RequestMapping(method = RequestMethod.GET, value = "/games/{gameId}/workers")
    @ResponseStatus(HttpStatus.OK)
    @ResponseBody
    List<Coordinate> getAllPossibleMoves(@PathVariable("gameId") Long gameId, @RequestParam("playerId") Long playerId, @RequestBody Worker selectedWorker){
        //this.gameService.authenticate(playerId, getMoveInfo.get("playerToken").toString());

        Optional<Game> game = this.gameRepository.findById(gameId);
        if(game.isEmpty()){throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Game with given gameId was not found.[getAllPossibleMoves()]");}

        Player player = this.playerService.getPlayerById(playerId).get();

        return player.getGod().getPossibleMoves(game.get(), selectedWorker);
    }


    @RequestMapping(method = RequestMethod.GET, value = "/games/{gameId}/buildings")
    @ResponseStatus(HttpStatus.OK)
    @ResponseBody
    List<Coordinate> getAllPossibleBuilds(@PathVariable("gameId") Long gameId, @RequestParam("playerId") Long playerId, @RequestBody Worker selectedWorker){
        //this.gameService.authenticate(playerId, getMoveInfo.get("playerToken").toString());

        Optional<Game> game = this.gameRepository.findById(gameId);
        if(game.isEmpty()){throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Game with given gameId was not found.[getAllPossibleMoves()]");}

        Player player = this.playerService.getPlayerById(playerId).get();

        return player.getGod().getPossibleBuilds(game.get(), selectedWorker);
    }


    @RequestMapping(method = RequestMethod.PUT, value = "/games/{gameId}/buildings")
    @ResponseStatus(HttpStatus.OK)
    @ResponseBody
    Game putLevelUp(@PathVariable Long gameId, @RequestParam Long playerId, @RequestParam("x") Integer x, @RequestParam("y") Integer y){
        Optional<Game> game = this.gameRepository.findById(gameId);
        if(game.isEmpty()){throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Game with given id not found. [putGame()]. ID:" + gameId);}

        Field field = game.get().getField();
        field.getBuilding(x, y).levelUp();
        this.gameService.saveBuildings(field.getField());

        Long buildId = this.gameService.createBuildObject(playerId, x,y);
        this.gameService.addCommandToHistory(buildId, gameId);

        this.gameRepository.save(game.get());
        return this.gameRepository.findById(gameId).get();
    }

    @RequestMapping(method = RequestMethod.PUT, value = "/games/{gameId}/workers")
    @ResponseStatus(HttpStatus.OK)
    @ResponseBody
    Game putMove(@PathVariable("gameId") Long gameId, @RequestParam("playerId") Long playerId,@RequestParam("x") int x, @RequestParam("y") int y, @RequestBody Worker selectedWorker){
        Optional<Game> game = this.gameRepository.findById(gameId);
        if(game.isEmpty()){throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Game with given id not found. [putMove()]. ID:" + gameId);}

        Player player = this.playerService.getPlayerById(playerId).get();
        Long workerId = null;
        for(Worker worker : player.getWorkerList()){
            if (worker.findXPosition() == selectedWorker.findXPosition() && worker.findYPosition() == selectedWorker.findYPosition()){
                workerId = worker.getId();
            }
            else {throw new ResponseStatusException(HttpStatus.NOT_FOUND,"Worker with given coordinates not found. [putMove()]");}
        }
        Worker worker = this.gameService.findWorker(workerId);
        worker.move(x,y);
        this.gameService.saveWorker(worker);
        //this.playerService.savePlayer(player);

        Long moveId = this.gameService.createMoveObject(playerId,selectedWorker.findXPosition(),selectedWorker.findYPosition(),x,y);
        this.gameService.addCommandToHistory(moveId,gameId);

        this.gameRepository.save(game.get());
        return this.gameRepository.findById(gameId).get();
    }

}

