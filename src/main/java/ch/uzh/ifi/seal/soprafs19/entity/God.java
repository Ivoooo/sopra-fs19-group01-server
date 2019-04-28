package ch.uzh.ifi.seal.soprafs19.entity;
import ch.uzh.ifi.seal.soprafs19.entity.Coordinate;
import ch.uzh.ifi.seal.soprafs19.entity.Game;
import ch.uzh.ifi.seal.soprafs19.entity.Player;
import ch.uzh.ifi.seal.soprafs19.entity.Worker;
import com.fasterxml.jackson.annotation.JsonIgnore;

import javax.persistence.*;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Entity
public class God implements Serializable {

    @Id
    @GeneratedValue
    private Long id;


    @Column
    private String name = "GOD";

    @OneToOne
    @JsonIgnore
    private Player player;

    public List<Coordinate> getPossibleMoves(Game game, Worker selectedWorker){
        Field field = game.getField();

        List<Coordinate> allMoves = selectedWorker.findNeighbouringSpaces();

        // remove all Neighbouring Buildings which are too high (more than + 1) or blocked
        List<Coordinate> allMoves2 = new ArrayList<>();
        for(Coordinate coordinate : allMoves){
            if(field.getLevelOf(coordinate.getX(), coordinate.getY())  <= 1+ field.getLevelOf(selectedWorker.findXPosition(),selectedWorker.findYPosition()) && !field.getBuilding(coordinate.getX(),coordinate.getY()).isBlocked()){
                allMoves2.add(coordinate);
            }
        }

        List<Coordinate> workerCoordinates = new ArrayList<>();
        workerCoordinates.add(game.getPlayers().get(0).getWorkerList().get(0).findPosition());
        workerCoordinates.add(game.getPlayers().get(0).getWorkerList().get(1).findPosition());
        workerCoordinates.add(game.getPlayers().get(1).getWorkerList().get(0).findPosition());
        workerCoordinates.add(game.getPlayers().get(1).getWorkerList().get(1).findPosition());

        //remove all Coordinates where a worker is placed
        for(Coordinate coordinate : workerCoordinates){
            allMoves2.remove(coordinate);
        }

        return allMoves2;
    }

    public List<Coordinate> getPossibleBuilds(Game game, Worker selectedWorker){
        Field field = game.getField();

        List<Coordinate> allMoves = selectedWorker.findNeighbouringSpaces();
        List<Coordinate> allMoves2 = new ArrayList<>();
        // remove all Neighbouring Buildings which are blocked
        for(Coordinate coordinate : allMoves){
            if(!field.getBuilding(coordinate.getX(), coordinate.getY()).isBlocked()){
                allMoves2.add(coordinate);
            }
        }
        return allMoves2;
    }

    public Player getPlayer() {
        return player;
    }

    public void setPlayer(Player player) {
        this.player = player;
    }

    public String getName() {return name;}

    public List<Coordinate> getPossibleMovesBasic(Game game, Worker selectedWorker) {
        Field field = game.getField();

        List<Coordinate> allMoves = selectedWorker.findNeighbouringSpaces();

        // remove all Neighbouring Buildings which are too high (more than + 1) or blocked
        List<Coordinate> allMoves2 = new ArrayList<>();
        for(Coordinate coordinate : allMoves){
            if(field.getLevelOf(coordinate.getX(), coordinate.getY())  <= 1+ field.getLevelOf(selectedWorker.findXPosition(),selectedWorker.findYPosition()) && !field.getBuilding(coordinate.getX(),coordinate.getY()).isBlocked()){
                allMoves2.add(coordinate);
            }
        }

        List<Coordinate> workerCoordinates = new ArrayList<>();
        workerCoordinates.add(game.getPlayers().get(0).getWorkerList().get(0).findPosition());
        workerCoordinates.add(game.getPlayers().get(0).getWorkerList().get(1).findPosition());
        workerCoordinates.add(game.getPlayers().get(1).getWorkerList().get(0).findPosition());
        workerCoordinates.add(game.getPlayers().get(1).getWorkerList().get(1).findPosition());

        //remove all Coordinates where a worker is placed
        for(Coordinate coordinate : workerCoordinates){
            allMoves2.remove(coordinate);
        }

        return allMoves2;
    }

    public List<Coordinate> getPossibleBuildsBasic(Game game, Worker selectedWorker) {
        Field field = game.getField();

        List<Coordinate> allMoves = selectedWorker.findNeighbouringSpaces();
        List<Coordinate> allMoves2 = new ArrayList<>();
        // remove all Neighbouring Buildings which are blocked
        for(Coordinate coordinate : allMoves){
            if(!field.getBuilding(coordinate.getX(), coordinate.getY()).isBlocked()){
                allMoves2.add(coordinate);
            }
        }
        return allMoves2;
    }

    public Game findLegalActionsAtBeginning(Game game){return game;}

    public Game findLegalActionsAfterMove(Game game){return game;}

    public Game findLegalActionsAfterBuild(Game game){return game;}

    public List<Coordinate> getPossibleMovesMinotaurOpponent(Game game, Worker selectedWorker) {
        Field field = game.getField();

        List<Coordinate> allMoves = selectedWorker.findNeighbouringSpaces();

        // Minotaur can move its opponents workers into a neighbouring space of any level
        List<Coordinate> allMoves2 = new ArrayList<>();
        for(Coordinate coordinate : allMoves){
            if(!field.getBuilding(coordinate.getX(),coordinate.getY()).isBlocked()){
                allMoves2.add(coordinate);
            }
        }

        List<Coordinate> workerCoordinates = new ArrayList<>();
        workerCoordinates.add(game.getPlayers().get(0).getWorkerList().get(0).findPosition());
        workerCoordinates.add(game.getPlayers().get(0).getWorkerList().get(1).findPosition());
        workerCoordinates.add(game.getPlayers().get(1).getWorkerList().get(0).findPosition());
        workerCoordinates.add(game.getPlayers().get(1).getWorkerList().get(1).findPosition());

        //remove all Coordinates where a worker is placed
        for(Coordinate coordinate : workerCoordinates){
            allMoves2.remove(coordinate);
        }

        return allMoves2;
    }

}
