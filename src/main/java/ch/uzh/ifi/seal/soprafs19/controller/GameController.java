package ch.uzh.ifi.seal.soprafs19.controller;
import ch.uzh.ifi.seal.soprafs19.constant.*;
import ch.uzh.ifi.seal.soprafs19.entity.*;
import ch.uzh.ifi.seal.soprafs19.repository.GameRepository;
import ch.uzh.ifi.seal.soprafs19.repository.GodRepository;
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

    @Autowired
    private final GodRepository godRepository;

    GameController(GameService gameService, UserService userService, GameRepository gameRepository, PlayerService playerService, GodRepository godRepository){
        this.gameService = gameService;
        this.userService = userService;
        this.gameRepository = gameRepository;
        this.playerService = playerService;
        this.godRepository = godRepository;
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



    @RequestMapping(method = RequestMethod.POST, value = "/games/{gameId}")
    @ResponseStatus(HttpStatus.ACCEPTED)
    @ResponseBody
    Game acceptChallenge(@RequestParam Long opponentId, @PathVariable Long gameId){

        Optional<Game> newGame = this.gameRepository.findById(gameId);

        if(newGame.isEmpty()){throw new ResponseStatusException(HttpStatus.NOT_FOUND, "game with given Id not found. [acceptChallenge()]");}

        //create and add owner Player
        Optional<User> owner = this.userService.getUserByToken(newGame.get().getOwnerToken());
        if(owner.isEmpty()){throw new ResponseStatusException(HttpStatus.NOT_FOUND, "owner via newGame token not found. [acceptChallenge()]");}


        this.playerService.createPlayer(owner.get());
        this.gameService.addPlayerToGame(gameId, owner.get().getId());
        this.playerService.initiateWorkers(owner.get().getId());
        this.playerService.createGodAndSet(newGame.get().getGameType(),owner.get().getId());

        // create and add opponent Player
        this.playerService.createPlayer(this.userService.getUser(opponentId).get());
        this.gameService.addPlayerToGame(gameId,opponentId);
        this.playerService.initiateWorkers(opponentId);
        this.playerService.createGodAndSet(newGame.get().getGameType(),opponentId);

        // create field
        this.gameService.createField(newGame.get());

        //game has started
        newGame.get().setStatus(GameStatus.RUNNING);
        newGame.get().setCurrentPlayer(newGame.get().getChallengedUserId());
        this.gameRepository.save(newGame.get());

        return this.gameRepository.findById(gameId).get();
    }



    @RequestMapping(method = RequestMethod.DELETE, value = "/games/{gameId}")
    @ResponseStatus(HttpStatus.OK)
    @ResponseBody
    void abandonGame(@PathVariable("gameId") Long gameId, @RequestParam("userId") Long userId, @RequestParam String userToken){
        this.gameService.authenticate(userId, userToken);
        Optional<Game> game = this.gameRepository.findById(gameId);
        if(game.isEmpty()){throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Game with given Id not found. [abandonGame()]");}

        /* TODO: this error is catched within the else clause (bad request)
        // trying to delete Game with GameStatus.DELETED
        if(this.gameRepository.findById(gameId).get().getStatus().equals(GameStatus.DELETED)){throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "This game is already deleted [abandonGame()]");}*/

        if(game.get().getStatus().equals(GameStatus.RUNNING)){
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
                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Opponent with given Id not found. [abandonGame()]");
            }
            this.gameService.deleteGameChallenge(gameId);
            opponent.get().setChallengedInGame(null);
            this.userService.saveUser(opponent.get());
        }else {throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Game to be deleted neither RUNNING nor PENDING.[abandonGame()]. status" + game.get().getStatus());}
    }


    /**
     * @param gameInfos Map with keys "ownerToken" and "gameType"
     * @return created Game
     */
    @RequestMapping(method = RequestMethod.POST, value = "/games")
    @ResponseStatus(HttpStatus.CREATED)
    @ResponseBody
    public Game createGame(@RequestBody Map gameInfos, @RequestParam("ownerId") Long ownerId, @RequestParam Long opponentId){
        this.gameService.authenticate(ownerId, gameInfos.get("ownerToken").toString());

        Game newGame = this.gameService.createGame(gameInfos.get("ownerToken").toString(), GameStatus.PENDING);
        if(gameInfos.get("gameType").equals("BASIC")){
            newGame.setGameType(GameType.BASIC);
        }else {newGame.setGameType(GameType.GODPOWER);}

        Optional<User> owner = this.userService.getUser(ownerId);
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

        this.gameService.moveWorker(selectedWorker.getId(),x,y);
        Long moveId = this.gameService.createMoveObject(playerId,selectedWorker.findXPosition(),selectedWorker.findYPosition(),x,y);
        this.gameService.addCommandToHistory(moveId,gameId);

        return this.gameRepository.findById(gameId).get();
    }

    @RequestMapping(method = RequestMethod.PUT, value = "/games/{gameId}/gods")
    @ResponseStatus(HttpStatus.ACCEPTED)
    @ResponseBody
    Game chooseGod(@PathVariable("gameId") Long gameId, @RequestParam("playerId") Long playerId, @RequestBody String godName){
        Optional<Game> game = this.gameRepository.findById(gameId);
        if(game.isEmpty()){throw new ResponseStatusException(HttpStatus.NOT_FOUND,"Cannot find game with id"+gameId+" [chooseGod()]");}
        System.out.println("###### GameController Stage 1");
        if(game.get().getGameType().equals(GameType.BASIC)){throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"No useage of gods in basic game [chooseGod()]");}

        //God chosenGod = this.playerService.createGodObject(god);
        List<God> gods = new ArrayList<>();
        gods.add(new ATLAS());
        gods.add(new BASICGOD());
        //check if player takes part in game
        //set opponentPlayer's god
        if(playerId.equals(game.get().getChallengedUserId())){/*|| playerId.equals(this.playerService.getPlayerByToken(game.get().getOwnerToken()).get().getId()))}*/
            for(var possibleGod: gods){
                System.out.println("opponentPlayer's godName: "+possibleGod.getName());
                if(possibleGod.getName().equals(godName)){
                    var chosenGod = possibleGod;
                    //Player player = this.playerService.getPlayerById(playerId).get();
                    Player player = this.playerService.getPlayerById(this.gameRepository.findById(gameId).get().getChallengedUserId()).get();
                    chosenGod.setPlayer(player);
                    player.setGod(chosenGod);
                    this.godRepository.save(chosenGod);
                    this.playerService.savePlayer(player);
                    this.gameRepository.save(game.get());
                    break;
                }
            }
            /*if (god.equals("ATLAS")) {
                var chosenGod = new ATLAS();
                System.out.println("###### GameController Stage 2");
                System.out.println("##### chosenGod: " + chosenGod.getName());
                Player player = this.playerService.getPlayerById(playerId).get();
                System.out.println("###### GameController Stage 3");
                chosenGod.setPlayer(player);
                System.out.println("###### GameController Stage 4");
                player.setGod(chosenGod);
                System.out.println("###### GameController Stage 5");
                this.godRepository.save(chosenGod);
                System.out.println("###### GameController Stage 6");
                this.playerService.savePlayer(player);
                System.out.println("###### GameController Stage 7");
            }*/
            /*
            // set Player's god
            for(var possibleGod: gods){
                if(possibleGod.getName().equals(god)){
                    Player player = this.playerService.getPlayerById(playerId).get();
                    possibleGod.setPlayer(player);
                    player.setGod(possibleGod);
                    this.godRepository.save(possibleGod);
                    this.playerService.savePlayer(player);
                    break;
                }*/
            //God chosenGod = god;
        }
        //set gameOwner's god
        else if(playerId.equals(this.playerService.getPlayerByToken(this.gameRepository.findById(gameId).get().getOwnerToken()).get().getId())){
            for(var possibleGod: gods){
                System.out.println("GameOwnerPlayer's godName "+possibleGod.getName());
                if(possibleGod.getName().equals(godName)){
                    var chosenGod = possibleGod;
                    //Player player = this.playerService.getPlayerById(playerId).get();
                    Player player = this.playerService.getPlayerByToken(this.gameRepository.findById(gameId).get().getOwnerToken()).get();
                    chosenGod.setPlayer(player);
                    player.setGod(chosenGod);
                    this.godRepository.save(chosenGod);
                    this.playerService.savePlayer(player);
                    this.gameRepository.save(game.get());
                    break;
                }
            }
        }
        else{throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Player"+playerId+" does not exist in this game [chooseGod()]");}
        //this.gameRepository.save(game.get());
        return game.get();
    }

}

