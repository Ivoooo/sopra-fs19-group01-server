package ch.uzh.ifi.seal.soprafs19.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import java.util.ArrayList;
import java.util.List;

@Entity
public class ATHENA extends God{
    @Id
    @GeneratedValue
    @JsonIgnore
    private Long id;

    @Column
    private String name = "ATHENA";

    public ATHENA(Player player){
        this.setPlayer(player);
    }

    public ATHENA(){}

    @Override
    public List<Coordinate> getPossibleMoves(Game game, Worker selectedWorker) {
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

    @Override
    public List<Coordinate> getPossibleBuilds(Game game, Worker selectedWorker) {
        Field field = game.getField();

        List<Coordinate> allMoves = selectedWorker.findNeighbouringSpaces();
        List<Coordinate> allMoves2 = new ArrayList<>();
        // remove all Neighbouring Buildings which are blocked
        for(Coordinate coordinate : allMoves){
            if(!field.getBuilding(coordinate.getX(), coordinate.getY()).isBlocked()){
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

    @Override
    public Game findLegalActionsAtBeginning(Game game) {
        if(!game.getLegalActions().isEmpty()){game.getLegalActions().clear();}
        game.getLegalActions().add("MOVE");
        return game;
    }

    @Override
    public Game findLegalActionsAfterMove(Game game){
        if(!game.getLegalActions().isEmpty()){game.getLegalActions().clear();}
        game.getLegalActions().add("BUILD");
        return game;
    }

    @Override
    public Game findLegalActionsAfterBuild(Game game){
        if(!game.getLegalActions().isEmpty()){game.getLegalActions().clear();}
        game.getLegalActions().add("FINISH");
        return game;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }
}
