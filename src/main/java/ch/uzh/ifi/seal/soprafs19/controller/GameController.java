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
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import javax.servlet.http.HttpServletResponse;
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

    @RequestMapping(method = RequestMethod.GET, value = "/games/{gameId}")
    @ResponseStatus(HttpStatus.OK)
    @ResponseBody
    Game getGame(@PathVariable("gameId") Long gameId){
        Optional<Game> askedGame = this.gameRepository.findById(gameId);

        if(askedGame.isEmpty()){
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Cannot find the game with gameId "+gameId+" [getGame()]");
        }
        else{return askedGame.get();}
    }

    @RequestMapping(method = RequestMethod.GET, value = "/games")
    @ResponseStatus(HttpStatus.OK)
    @ResponseBody
    Iterable<Game> getAllGames(){
        return this.gameRepository.findAll();
    }

    /**
     * @param opponentInfo Map with keys "opponentToken" and "opponentId"
     * @return accepted Game
     */
    @RequestMapping(method = RequestMethod.POST, value = "/games/{gameId}")
    @ResponseStatus(HttpStatus.ACCEPTED)
    @ResponseBody
    Game acceptChallenge(@RequestBody Map opponentInfo, @PathVariable Long gameId){
        this.userService.authenticate(Long.valueOf((String)opponentInfo.get("opponentId")), opponentInfo.get("opponentToken").toString());

        Optional<Game> newGame = this.gameRepository.findById(gameId);
        if(newGame.isEmpty()){
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "game with given Id not found. [acceptChallenge()]");
        }

        //create and add owner Player
        Optional<User> owner = this.userService.getUserByToken(newGame.get().getOwnerToken());
        if(owner.isEmpty()){
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "owner via newGame token not found. [acceptChallenge()]");
        }

        this.playerService.createPlayer(owner.get());
        this.gameService.addPlayerToGame(gameId, owner.get().getId());
        this.playerService.initiateWorkers(owner.get().getId());
        if(newGame.get().getGameType().equals(GameType.BASIC)){
            this.playerService.createGodAndSet(owner.get().getId());
        }

        // create and add opponent Player
        this.playerService.createPlayer(this.userService.getUser(Long.valueOf((String)opponentInfo.get("opponentId"))).get());
        this.gameService.addPlayerToGame(gameId,Long.valueOf((String)opponentInfo.get("opponentId")));
        this.playerService.initiateWorkers(Long.valueOf((String)opponentInfo.get("opponentId")));
        if(newGame.get().getGameType().equals(GameType.BASIC)){
            this.playerService.createGodAndSet(Long.valueOf((String)opponentInfo.get("opponentId")));
        }

        // create field
        this.gameService.createField(newGame.get());

        //game has started
        newGame.get().setStatus(GameStatus.RUNNING);
        newGame.get().setCurrentPlayer(newGame.get().getChallengedUserId());


        this.gameRepository.save(newGame.get());

        return this.gameRepository.findById(gameId).get();
    }


    /**
     * @param userInfo Map with keys "userToken" and "userId"
     */
    @RequestMapping(method = RequestMethod.DELETE, value = "/games/{gameId}")
    @ResponseStatus(HttpStatus.OK)
    @ResponseBody
    void abandonGame(@PathVariable("gameId") Long gameId,@RequestBody Map userInfo){
        this.userService.authenticate(Long.valueOf((String)userInfo.get("userId")), userInfo.get("userToken").toString());
        Optional<Game> game = this.gameRepository.findById(gameId);
        if(game.isEmpty()){
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Game with given Id not found. [abandonGame()]");
        }
        Long opponentId = game.get().getChallengedUserId();

        if(game.get().getStatus().equals(GameStatus.RUNNING)){
            this.gameService.abandonGame(gameId);

        }

        if(game.get().getStatus().equals(GameStatus.PENDING)) {

            // When Game challenge is rejected, challengedUser is no longer blocked for challenges
            User owner = this.userService.findUserByToken(game.get().getOwnerToken());
            Optional<User> opponent = this.userService.getUser(opponentId);
            if (opponent.isEmpty()) {
                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Opponent with given Id not found. [abandonGame()]");
            }
            this.gameService.deleteGameChallenge(gameId);
            this.userService.freeUserFromGame(opponent.get());
            this.userService.freeUserFromGame(owner);
        }
    }


    /**
     * @param gameInfos Map with keys "ownerId", "opponentID", "ownerToken" and "gameType"
     * @return created Game
     */
    @RequestMapping(method = RequestMethod.POST, value = "/games")
    @ResponseStatus(HttpStatus.CREATED)
    @ResponseBody
    public Game createGame(@RequestBody Map gameInfos){
        this.userService.authenticate(Long.valueOf((String) gameInfos.get("ownerId")), gameInfos.get("ownerToken").toString());

        Game newGame = this.gameService.createGame(gameInfos.get("ownerToken").toString(), GameStatus.PENDING);
        if(("BASIC").equals(gameInfos.get("gameType"))){
            newGame.setGameType(GameType.BASIC);
        }else {newGame.setGameType(GameType.GODPOWER);}

        Optional<User> owner = this.userService.getUser(Long.valueOf((String) gameInfos.get("ownerId")));
        Optional<User> opponent = this.userService.getUser(Long.valueOf((String) gameInfos.get("opponentId")));
        if (opponent.isEmpty()){
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Opponent not found with given ID.");
        }

        if(opponent.get().getChallengedInGame()!= null){
            throw new ResponseStatusException(HttpStatus.NOT_ACCEPTABLE,"User is already challenged!. [createGame()]");
        }
        owner.get().setChallengedInGame(newGame.getId());
        newGame.setChallengedUserId(opponent.get().getId());
        opponent.get().setChallengedInGame(newGame.getId());
        this.userService.saveUser(opponent.get());
        this.userService.saveUser(owner.get());
        this.gameRepository.save(newGame);
        return newGame;
    }


    @RequestMapping(method = RequestMethod.GET, value = "/games/{gameId}/workers")
    @ResponseStatus(HttpStatus.OK)
    @ResponseBody
    List<Coordinate> getAllPossibleMoves(@PathVariable("gameId") Long gameId, @RequestParam("playerId") Long playerId, @RequestParam("workerId") Long workerId){
        //this.gameService.authenticate(playerId, getMoveInfo.get("playerToken").toString());
        Optional<Game> game = this.gameRepository.findById(gameId);
        if(game.isEmpty()){
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Game with given gameId was not found.[getAllPossibleMoves()]");
        }

        Worker selectedWorker = this.gameService.findWorker(workerId);
        Player player = this.playerService.getPlayerById(playerId).get();

        return player.getGod().getPossibleMoves(game.get(), selectedWorker);
    }


    @RequestMapping(method = RequestMethod.GET, value = "/games/{gameId}/buildings")
    @ResponseBody
    List<Coordinate> getAllPossibleBuilds(@PathVariable("gameId") Long gameId, @RequestParam("playerId") Long playerId,@RequestParam("workerId") Long workerId, HttpServletResponse response){
        //this.gameService.authenticate(playerId, getMoveInfo.get("playerToken").toString());

        Optional<Game> game = this.gameRepository.findById(gameId);
        if(game.isEmpty()){
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Game with given gameId was not found.[getAllPossibleMoves()]");
        }

        Worker selectedWorker = this.gameService.findWorker(workerId);
        Player player = this.playerService.getPlayerById(playerId).get();

        List<Coordinate> allBuilds = player.getGod().getPossibleBuilds(game.get(), selectedWorker);
        Long otherPlayerId = null;
        for(Player otherOne: game.get().getPlayers()){
            if(!otherOne.getId().equals(playerId)){
                otherPlayerId = otherOne.getId();
            }
        }

        if(otherPlayerId==null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "other Player not identified. [putLevelUp()]");
        }

        response.setStatus(HttpServletResponse.SC_OK);
        if(allBuilds.isEmpty()){
            game.get().setCurrentPlayer(otherPlayerId);
            response.setStatus(HttpServletResponse.SC_ACCEPTED);
            game.get().setStatus(GameStatus.FINISHED);
            this.userService.freeUserFromGame(this.userService.getUser(otherPlayerId).get());
            this.userService.freeUserFromGame(this.userService.getUser(playerId).get());
            this.userService.increaseUserScoreByPlayerId(game.get().getCurrentPlayer());
        }
        return allBuilds;
    }


    /**
     * @param gameInfos Map with keys "playerId", "workerId", "token", "x", "y"
     * @return created Game
     */
    @RequestMapping(method = RequestMethod.POST, value = "/games/{gameId}/workers")
    @ResponseStatus(HttpStatus.OK)
    @ResponseBody
    Game setWorkers(@PathVariable("gameId") Long gameId,@RequestBody Map gameInfos){

        this.userService.authenticate(Long.valueOf((String)gameInfos.get("playerId")), gameInfos.get("token").toString());

        Long playerId = Long.valueOf((String)gameInfos.get("playerId"));
        Long workerId = Long.valueOf((String)gameInfos.get("workerId"));
        int x = Integer.parseInt(gameInfos.get("x").toString());
        int y = Integer.parseInt(gameInfos.get("y").toString());


        Game game = this.gameRepository.findById(gameId).get();
        Worker worker = this.gameService.getWorker(workerId);
        if(worker.getX() != -1 || worker.getY() != -1){
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Worker already set. coordinate not on (-1,-1). [setWorkers()]. workerId: " +workerId+", X: "+worker.getX()+", Y: "+worker.getY());
        }

        this.gameService.setWorker(workerId, x, y);

        if(game.getLegalActions().isEmpty()){
            this.playerService.getPlayerById(game.getCurrentPlayer()).get().getGod().findLegalActionsAtBeginning(game);
        }

        this.gameRepository.save(game);

        return this.gameRepository.findById(gameId).get();
    }

    /**
     * @param gameInfos Map with keys "playerId", "workerId", "token", "x", "y", "buildDome"
     * @return created Game
     */
    @RequestMapping(method = RequestMethod.PUT, value = "/games/{gameId}/buildings")
    @ResponseBody
    Game putLevelUp(@PathVariable Long gameId, @RequestBody Map gameInfos, HttpServletResponse response){

        this.userService.authenticate(Long.valueOf((String)gameInfos.get("playerId")), gameInfos.get("token").toString());

        Long playerId = Long.valueOf((String)gameInfos.get("playerId"));
        int x = Integer.parseInt(gameInfos.get("x").toString());
        int y = Integer.parseInt(gameInfos.get("y").toString());

        Game game = this.gameRepository.findById(gameId).get();

        Optional<Player> currentPlayer = this.playerService.getPlayerById(playerId);
        if(currentPlayer.isEmpty()){
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,"Player could not be identified. [putLevelUp()]");
        }

        Field field = game.getField();
        if(currentPlayer.get().getGod() instanceof ATLAS){
            if(Boolean.valueOf(gameInfos.get("buildDome").toString()).equals(true)&& !field.getBuilding(x,y).isBlocked()){
                field.getBuilding(x,y).setBlocked(true);
            }
            else{
                field.getBuilding(x,y).levelUp();
            }
        }
        else{
            field.getBuilding(x, y).levelUp();
        }
        this.gameService.saveBuildings(field.getField());

        Long buildId = this.gameService.createBuildObject(playerId, x,y);
        this.gameService.addCommandToHistory(buildId, gameId);
        response.setStatus(HttpServletResponse.SC_OK);
        Long otherPlayerId = null;
        for(Player player: game.getPlayers()){
            if(!player.getId().equals(playerId)){
                otherPlayerId = player.getId();
            }
        }

        if(otherPlayerId==null){
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,"other Player not identified. [putLevelUp()]");
        }
        Player otherPlayer = this.playerService.getPlayerById(otherPlayerId).get();


        if(otherPlayer.getGod().getPossibleMoves(game,
                otherPlayer.getWorkerList().get(0)).isEmpty() &&
                otherPlayer.getGod().getPossibleMoves(game,
                        otherPlayer.getWorkerList().get(1)).isEmpty()){
            response.setStatus(HttpServletResponse.SC_ACCEPTED);
            game.setStatus(GameStatus.FINISHED);
            this.userService.freeUserFromGame(this.userService.getUser(otherPlayerId).get());
            this.userService.freeUserFromGame(this.userService.getUser(playerId).get());
            this.userService.increaseUserScoreByPlayerId(currentPlayer.get().getId());
        }
        game = this.playerService.getPlayerById(playerId).get().getGod().findLegalActionsAfterBuild(game);

        this.gameRepository.save(game);
        return this.gameRepository.findById(gameId).get();
    }

    /**
     * @param gameInfos Map with keys "playerId", "workerId", "token", "x", "y"
     * @return created Game
     */
    @RequestMapping(method = RequestMethod.PUT, value = "/games/{gameId}/workers")
    @ResponseBody
    Game putMove(@PathVariable("gameId") Long gameId, @RequestBody Map gameInfos ,HttpServletResponse response){

        this.userService.authenticate(Long.valueOf((String)gameInfos.get("playerId")), gameInfos.get("token").toString());

        Long playerId = Long.valueOf((String)gameInfos.get("playerId"));
        int x = Integer.parseInt(gameInfos.get("x").toString());
        int y = Integer.parseInt(gameInfos.get("y").toString());

        Game game = this.gameRepository.findById(gameId).get();
        Player currentPlayer = this.playerService.getPlayerById(playerId).get();

        response.setStatus(HttpServletResponse.SC_OK);
        Worker selectedWorker = this.gameService.getWorker(Long.valueOf((String)gameInfos.get("workerId")));

        // Minotaur moves opponent
        Long otherPlayerId = null;
        for(Player player: game.getPlayers()){
            if(!player.getId().equals(playerId)){
                otherPlayerId = player.getId();
            }
        }

        Coordinate destination = new Coordinate(x,y);
        if(currentPlayer.getGod() instanceof MINOTAUR && this.gameService.getWorkerPlaces(gameId).contains(destination)){

            response.setStatus(HttpServletResponse.SC_OK);
            if(otherPlayerId==null){
                throw new ResponseStatusException(HttpStatus.NOT_FOUND,"other Player not identified. [putLevelUp()]");
            }

            Worker opponentWorker2Move = game.findWorkerByXY(x,y);
            opponentWorker2Move.move(opponentWorker2Move.getX() + (opponentWorker2Move.getX() - selectedWorker.getX()), opponentWorker2Move.getY() + (opponentWorker2Move.getY() - selectedWorker.getY()));
            this.gameService.saveWorker(opponentWorker2Move);
        }

        int originLevel;
        int destinationLevel;
        originLevel = game.getField().getLevelOf(selectedWorker.findXPosition(), selectedWorker.findYPosition());
        destinationLevel = game.getField().getLevelOf(x, y);
        Long moveId = this.gameService.createMoveObject(playerId, selectedWorker.findXPosition(), selectedWorker.findYPosition(), x, y, originLevel, destinationLevel);
        this.gameService.moveWorker(selectedWorker.getId(), x, y);
        this.gameService.addCommandToHistory(moveId, gameId);

        // if player which moved is pan, we need to check the winning condition
        if (currentPlayer.getGod() instanceof PAN && this.gameService.panWinCheck(moveId)) {
            response.setStatus(HttpServletResponse.SC_ACCEPTED);
            game.setStatus(GameStatus.FINISHED);
            this.userService.freeUserFromGame(this.userService.getUser(otherPlayerId).get());
            this.userService.freeUserFromGame(this.userService.getUser(playerId).get());
            this.userService.increaseUserScoreByPlayerId(currentPlayer.getId());
        }

        // if player which moved is apollo, we need to check if he moved on one of the opponent worker's place and swap accordingly
        if (currentPlayer.getGod().getClass().equals(APOLLO.class)) {
            this.gameService.checkAndSwap(moveId, playerId, game);
        }

        game = currentPlayer.getGod().findLegalActionsAfterMove(game);

        if (game.getField().getLevelOf(x, y) == 3) {
            response.setStatus(HttpServletResponse.SC_ACCEPTED);
            game.setStatus(GameStatus.FINISHED);
            this.userService.freeUserFromGame(this.userService.getUser(otherPlayerId).get());
            this.userService.increaseUserScoreByPlayerId(currentPlayer.getId());
        }

        this.gameRepository.save(game);
        return this.gameRepository.findById(gameId).get();
    }

    /**
     * @param gameInfos Map with keys "playerId", "token" and "godName"
     * @return updated Game
     */
    @RequestMapping(method = RequestMethod.PUT, value = "/games/{gameId}/gods")
    @ResponseStatus(HttpStatus.OK)
    @ResponseBody
    Game chooseGod(@PathVariable("gameId") Long gameId,@RequestBody Map gameInfos){
        this.userService.authenticate(Long.valueOf((String)gameInfos.get("playerId")), gameInfos.get("token").toString());

        Optional<Game> game = this.gameRepository.findById(gameId);
        if(game.isEmpty()){
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,"Cannot find game with id"+gameId+" [chooseGod()]");
        }
        if(game.get().getGameType().equals(GameType.BASIC)){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"No useage of gods in basic game [chooseGod()]");
        }


        if(this.playerService.getPlayerById(Long.valueOf((String)gameInfos.get("playerId"))).get().getGod() == null) {
            this.playerService.createSpecialGodAndSet(Long.valueOf((String)gameInfos.get("playerId")), gameInfos.get("godName").toString());
        }

        Player otherPlayer = new Player();
        for(Player player : game.get().getPlayers()){
            if(!player.getId().equals(Long.valueOf((String)gameInfos.get("playerId")))){
                otherPlayer = player;
            }
        }
        String otherGod = null;
        for (String god1 : game.get().getGods()){
            if(!god1.equals(gameInfos.get("godName"))){
                otherGod = god1;
            }
        }

        this.playerService.createSpecialGodAndSet(otherPlayer.getId(),otherGod);


        return this.gameRepository.findById(gameId).get();
    }

    /**
     * @param gameInfos Map with keys "playerId", "token" and "godNames"
     * @return updated Game
     */
    @RequestMapping(method = RequestMethod.POST, value = "/games/{gameId}/gods")
    @ResponseStatus(HttpStatus.OK)
    @ResponseBody
    Game setGods(@PathVariable("gameId") Long gameId, @RequestBody Map gameInfos){

        this.userService.authenticate(Long.valueOf((String)gameInfos.get("playerId")), gameInfos.get("token").toString());

        Optional<Game> game = this.gameRepository.findById(gameId);
        if(game.isEmpty()){
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,"Cannot find game with id"+gameId+" [chooseGod()]");
        }
        if(game.get().getGameType().equals(GameType.BASIC)){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"No useage of gods in basic game [chooseGod()]");
        }

        List<String> godNames = (List<String>) gameInfos.get("godNames");
        List<String> gods = new ArrayList<>();
        gods.add(godNames.get(0));
        gods.add(godNames.get(1));
        game.get().setGods(gods);
        this.gameRepository.save(game.get());
        return this.gameRepository.findById(gameId).get();
    }

    /**
     * @param gameInfos Map with keys "playerId", "token"
     * @return updated Game
     */
    @RequestMapping(method = RequestMethod.PUT, value = "/games/{gameId}/currentPlayer")
    @ResponseStatus(HttpStatus.OK)
    @ResponseBody
    Game changeTurn(@PathVariable Long gameId, @RequestBody Map gameInfos){

        this.userService.authenticate(Long.valueOf((String)gameInfos.get("playerId")), gameInfos.get("token").toString());

        Game game = this.gameRepository.findById(gameId).get();

        ArrayList<Worker> workerList = new ArrayList<>();
        Boolean workerSettingMode = false;
        workerList.addAll(game.getPlayers().get(0).getWorkerList());
        workerList.addAll(game.getPlayers().get(1).getWorkerList());
        for(Worker worker : workerList){
            if(worker.getY() == -1 || worker.getX() == -1){
                workerSettingMode = true;
                break;
            }
        }

        if(game.getLegalActions().contains("FINISH") || workerSettingMode){
        for(Player player: game.getPlayers()){
            if(!player.getId().equals(Long.valueOf((String)gameInfos.get("playerId")))){
                game.setCurrentPlayer(player.getId());}
        }
        game = this.playerService.getPlayerById(game.getCurrentPlayer()).get().getGod().findLegalActionsAtBeginning(game);
        this.gameRepository.save(game);
        }
        return this.gameRepository.findById(gameId).get();
    }

    /**
     * @param gameInfos Map with keys "playerId", "token"
     * @return updated Game
     */
    @RequestMapping(method = RequestMethod.PUT, value = "/quickgame/{gameId}")
    @ResponseStatus(HttpStatus.OK)
    @ResponseBody
    public Game quickGame(@PathVariable("gameId") Long gameId, @RequestBody Map gameInfos){

        this.userService.authenticate(Long.valueOf((String)gameInfos.get("playerId")), gameInfos.get("token").toString());

        Optional<Game> game = this.gameRepository.findById(gameId);
        if(game.isEmpty()){
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Game with given Id not found. [quickGame()]");
        }

        this.gameService.replaceField(gameId);
        this.playerService.getPlayerById(game.get().getCurrentPlayer()).get().getGod().findLegalActionsAtBeginning(game.get());
        this.gameService.wipeActionHistory(gameId);
        return this.gameRepository.findById(gameId).get();
    }

    /**
     * @param gameInfos Map with keys "playerId", "token"
     * @return updated Game
     */
    @RequestMapping(method = RequestMethod.DELETE, value = "/games/{gameId}/players")
    @ResponseStatus(HttpStatus.OK)
    @ResponseBody
    public void deletePlayers(@PathVariable("gameId") Long gameId, @RequestBody Map gameInfos){

        this.userService.authenticate(Long.valueOf((String)gameInfos.get("playerId")), gameInfos.get("token").toString());

        Optional<Game> game = this.gameRepository.findById(gameId);
        if(game.isEmpty()){
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Game with given Id not found. [deletePlayers()]");
        }
        this.userService.freeUserFromGame(this.userService.getUser(Long.valueOf((String)gameInfos.get("playerId"))).get());
        this.playerService.deletePlayer(Long.valueOf((String)gameInfos.get("playerId")));
    }

    @RequestMapping(method = RequestMethod.GET, value = "/games/scoreBoard")
    @ResponseStatus(HttpStatus.OK)
    @ResponseBody
    public List<User> getScoreBoard(){
        return this.userService.getScoreBoard();
    }
}

