package ch.uzh.ifi.seal.soprafs19.service;

import ch.uzh.ifi.seal.soprafs19.constant.GameStatus;
import ch.uzh.ifi.seal.soprafs19.entity.*;
import ch.uzh.ifi.seal.soprafs19.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import javax.transaction.Transactional;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class GameService {

    private final GameRepository gameRepository;
    private final PlayerRepository playerRepository;
    private final UserRepository userRepository;
    private final FieldRepository fieldRepository;
    private final WorkerRepository workerRepository;
    private final BuildingRepository buildingRepository;
    private final ActionCommandRepository actionCommandRepository;

    @Autowired
    protected GameService(GameRepository gameRepository,ActionCommandRepository actionCommandRepository,BuildingRepository buildingRepository, PlayerRepository playerRepository, UserRepository userRepository, FieldRepository fieldRepository, WorkerRepository workerRepository){
        this.gameRepository = gameRepository;
        this.playerRepository = playerRepository;
        this.userRepository = userRepository;
        this.fieldRepository = fieldRepository;
        this.workerRepository = workerRepository;
        this.buildingRepository= buildingRepository;
        this.actionCommandRepository = actionCommandRepository;
    }

    public Game createGame(String GameOwnerToken,  GameStatus status) {
        Game newGame = new Game();
        newGame.setOwner(GameOwnerToken);
        newGame.setStatus(status);
        gameRepository.save(newGame);
        return newGame;
    }

    public void deleteGameChallenge(Long GameId) {
        Optional<Game> game = this.gameRepository.findById(GameId);

        //if (this.userRepository.findByToken(token).isEmpty()){throw new ResponseStatusException(HttpStatus.UNAUTHORIZED,"user with given token not found");}
        if (game.isEmpty()){throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Game with given ID not found.");}

        //TODO: you have to accept first in order to create players. Here we decline the challenge request, so we don't have any players yet
        //this.playerRepository.deleteAll(game.get().getPlayers());  // TODO-Note: if Game is deleted Player get deleted too.
        game.get().setStatus(GameStatus.DELETED);

        this.gameRepository.save(game.get());

    }

    public void abandonGame(Long gameId){
        Game game = this.gameRepository.findById(gameId).get();
        game.setStatus(GameStatus.DELETED);

        Player player1 = this.playerRepository.findById(game.getPlayers().get(0).getId()).get();
        Player player2 = this.playerRepository.findById(game.getPlayers().get(1).getId()).get();

        //this.playerRepository.delete(player1);
        //this.playerRepository.delete(player2);
        this.gameRepository.save(game);
    }

    public void saveField(Field field){
        this.buildingRepository.saveAll(field.getField());
        this.fieldRepository.save(field);
    }

    public void saveBuildings(List<Building> buildings){
        this.buildingRepository.saveAll(buildings);
    }

    public void addPlayerToGame(Long gameId, Long playerId){
        Player player = this.playerRepository.findById(playerId).get();

        Game game = this.gameRepository.findById(gameId).get();

        game.addToPlayers(player);
        this.gameRepository.save(game);
        player.addToGames(game);
        this.playerRepository.save(player);
    }

    public Worker getWorker(Long workerId){
        Optional<Worker> worker = this.workerRepository.findById(workerId);
        if(worker.isEmpty()){
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Worker with following id not found [getWorker()]. ID: " +workerId);
        }
        return worker.get();
    }

    public void wipeActionHistory(Long gameId){
        this.actionCommandRepository.deleteAll(this.gameRepository.findById(gameId).get().getActionHistory());
    }

    public List<Coordinate> getWorkerPlaces(Long gameId){
        Game game = this.gameRepository.findById(gameId).get();
        List<Coordinate> workerPositions = new ArrayList<>();

        workerPositions.add(game.getPlayers().get(0).getWorkerList().get(0).findPosition());
        workerPositions.add(game.getPlayers().get(0).getWorkerList().get(1).findPosition());
        workerPositions.add(game.getPlayers().get(1).getWorkerList().get(0).findPosition());
        workerPositions.add(game.getPlayers().get(1).getWorkerList().get(1).findPosition());
        return workerPositions;
    }

    public void setWorker(Long workerId, int x, int y){
        Worker worker = this.workerRepository.findById(workerId).get();
        worker.move(x,y);
        this.workerRepository.save(worker);
    }

    public Long createBuildObject(Long playerId, int x, int y){
        Build build = new Build(x, y);
        build.setPlayer(this.playerRepository.findById(playerId).get());
        this.actionCommandRepository.save(build);
        return build.getId();
    }

    public void addCommandToHistory(Long buildId, Long gameId){
        ActionCommand command = this.actionCommandRepository.findById(buildId).get();
        Game game = this.gameRepository.findById(gameId).get();
        command.setOfGame(game);
        game.addToHistory(command);
        this.actionCommandRepository.save(command);
        this.gameRepository.save(game);
    }

    public Worker findWorker(Long workerId){
        return this.workerRepository.findById(workerId).get();

    }

    public void moveWorker(Long workerId, int x, int y){
        Worker worker = this.workerRepository.findById(workerId).get();
        worker.move(x,y);
        this.workerRepository.save(worker);
    }

    public void saveWorker(Worker worker){
        this.workerRepository.save(worker);
    }

    public Long createMoveObject(Long playerId, int ox, int oy, int dx, int dy, int originLevel, int destinationLevel){
        Player player = this.playerRepository.findById(playerId).get();
        Move move = new Move(player, dx, dy, ox, oy, originLevel, destinationLevel);
        move.setPlayer(player);
        this.actionCommandRepository.save(move);
        return move.getId();
    }

    public void createField(Game game){
        Field field = new Field();
        field.setGame(game);
        field.fieldConstructor();
        this.fieldRepository.save(field);
        for(Building building : field.getField()){
            building.setField(field);
            buildingRepository.save(building);
        }
        game.setField(field);
        this.gameRepository.save(game);
        this.buildingRepository.saveAll(field.getField());
    }

    public boolean panWinCheck(Long moveId){
        System.out.println("\n ##### PAN WIN CHECK HERE: ");
        Move move = (Move) this.actionCommandRepository.findById(moveId).get();
        System.out.println("\n ##### MOVE ORIGIN LEVEL: " + move.getOriginLevel()+ ", DESTINATION LEVEL: " + move.getDestinationLevel());
        return (move.getDestinationLevel() +2 <= move.getOriginLevel());
    }

    public void checkAndSwap(Long moveId, Long playerId, Game game){
        Move move = (Move) this.actionCommandRepository.findById(moveId).get();
        Player otherPlayer = null;
        for(Player player : game.getPlayers()){
            if (!player.getId().equals(playerId)){
                otherPlayer = player;
            }
        }
        if(otherPlayer == null){
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "other Player could not be identified. [checkSwap() Apollo,GameService]");
        }
        int destinationX =  move.getDestinationX();
        int destinationY = move.getDestinationY();

        Coordinate toBeChecked = new Coordinate(destinationX,destinationY);
        List<Worker> opponentsWorker = otherPlayer.getWorkerList();

        //check and swap
        for(Worker worker: opponentsWorker){
            if(toBeChecked.equals(worker.findPosition())){
                worker.setX(move.getOriginX());
                worker.setY(move.getOriginY());
                break;
            }
        }
    }

    public void replaceField(Long gameId){
        Game game = this.gameRepository.findById(gameId).get();
        Long fieldId = game.getField().getIde();
        Field field = this.fieldRepository.findById(fieldId).get();
        field.getField().get(0).setLevel(0);
        field.getField().get(1).setLevel(0);// (1,0)
        field.getField().get(2).setLevel(2);// (2,0)
        field.getField().get(3).setLevel(3);
        field.getField().get(4).setLevel(4);

        field.getField().get(5).setLevel(0); // (0,1)
        field.getField().get(6).setLevel(1); // (1,1)
        field.getField().get(7).setLevel(2);
        field.getField().get(8).setLevel(1);
        field.getField().get(9).setLevel(0);

        field.getField().get(10).setLevel(0); // (0,2)
        field.getField().get(11).setLevel(1); // (1,2)
        field.getField().get(12).setLevel(2);
        field.getField().get(13).setLevel(3);
        field.getField().get(14).setLevel(4);

        field.getField().get(15).setLevel(4);
        field.getField().get(16).setLevel(3);
        field.getField().get(17).setLevel(2);
        field.getField().get(18).setLevel(1);
        field.getField().get(19).setLevel(0);

        field.getField().get(20).setLevel(0);
        field.getField().get(21).setLevel(1);
        field.getField().get(22).setLevel(2);
        field.getField().get(23).setLevel(3);
        field.getField().get(24).setLevel(4);
/*
        field.getField().get(0).setLevel(1);
        field.getField().get(1).setLevel(4);
        field.getField().get(2).setLevel(3);
        field.getField().get(3).setLevel(4);
        field.getField().get(4).setLevel(2);

        field.getField().get(5).setLevel(1);
        field.getField().get(6).setLevel(1);
        field.getField().get(7).setLevel(3);
        field.getField().get(8).setLevel(2);
        field.getField().get(9).setLevel(4);

        field.getField().get(10).setLevel(2);
        field.getField().get(11).setLevel(2);
        field.getField().get(12).setLevel(4);
        field.getField().get(13).setLevel(1);
        field.getField().get(14).setLevel(1);

        field.getField().get(15).setLevel(0);
        field.getField().get(16).setLevel(4);
        field.getField().get(17).setLevel(0);
        field.getField().get(18).setLevel(2);
        field.getField().get(19).setLevel(3);

        field.getField().get(20).setLevel(2);
        field.getField().get(21).setLevel(3);
        field.getField().get(22).setLevel(2);
        field.getField().get(23).setLevel(1);
        field.getField().get(24).setLevel(0);

        player1.getWorkerList().get(0).move(1,1);
        player1.getWorkerList().get(1).move(3,1);

        player2.getWorkerList().get(0).move(0,3);
        player2.getWorkerList().get(1).move(3,3);
        */

        this.buildingRepository.saveAll(field.getField());
        Player player1 = game.getPlayers().get(0);
        player1.getWorkerList().get(0).move(0,0);
        player1.getWorkerList().get(1).move(1,0);

        Player player2 = game.getPlayers().get(1);
        player2.getWorkerList().get(0).move(0,4);
        player2.getWorkerList().get(1).move(1,4);
        this.workerRepository.saveAll(player1.getWorkerList());
        this.workerRepository.saveAll(player2.getWorkerList());


        this.gameRepository.save(game);



        //this.fieldRepository.save(field);
    }
}