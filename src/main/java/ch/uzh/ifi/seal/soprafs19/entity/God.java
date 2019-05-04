package ch.uzh.ifi.seal.soprafs19.entity;
import ch.uzh.ifi.seal.soprafs19.entity.Coordinate;
import ch.uzh.ifi.seal.soprafs19.entity.Game;
import ch.uzh.ifi.seal.soprafs19.entity.Player;
import ch.uzh.ifi.seal.soprafs19.entity.Worker;
import com.fasterxml.jackson.annotation.JsonIgnore;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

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

    public Long getId() {
        return id;
    }

    public String getName() {return name;}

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
        // check athena condition
        this.checkAthenaCondition(game, this.getPlayer().getId(), selectedWorker, allMoves2);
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

    public Player getPlayer() {
        return player;
    }

    public void setPlayer(Player player) {
        this.player = player;
    }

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
        // check athena condition
        this.checkAthenaCondition(game, this.getPlayer().getId(), selectedWorker, allMoves2);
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

    public Game findLegalActionsAtBeginning(Game game){
        game.getLegalActions().removeAll(game.getLegalActions());
        game.addToLegalActions("MOVE");
        return game;}

    public Game findLegalActionsAfterMove(Game game){
        game.getLegalActions().removeAll(game.getLegalActions());
        game.addToLegalActions("BUILD");
        return game;
    }

    public Game findLegalActionsAfterBuild(Game game){
        game.getLegalActions().removeAll(game.getLegalActions());
        game.addToLegalActions("FINISH");
        return game;
    }

    public List<Coordinate> getPossibleMovesMinotaurOpponent(Game game, Worker selectedWorker) {
        System.out.println("\n ######## getPossibleMovesMinotaurOpponent for W_ID: " + selectedWorker.getId() +"\n");
        Field field = game.getField();

        List<Coordinate> allMoves = selectedWorker.findNeighbouringSpaces();
        for(Coordinate coordinate : allMoves){
            System.out.println("### Neighbouring Spaces of Worker X: " + coordinate.getX() + ", Y: " + coordinate.getY());
        }

        // Minotaur can move its opponents workers into a neighbouring space of any level
        List<Coordinate> allMoves2 = new ArrayList<>();
        for(Coordinate coordinate : allMoves){
            if(!field.getBuilding(coordinate.getX(),coordinate.getY()).isBlocked() && field.getLevelOf(coordinate.getX(),coordinate.getY()) < 3){
                System.out.println("###### one of the Coordinates which is not blocked X: " + coordinate.getX()+ ", Y: " + coordinate.getY());
                allMoves2.add(coordinate);
            }
        }
        System.out.println("\n");

        List<Coordinate> workerCoordinates = new ArrayList<>();
        workerCoordinates.add(game.getPlayers().get(0).getWorkerList().get(0).findPosition());
        workerCoordinates.add(game.getPlayers().get(0).getWorkerList().get(1).findPosition());
        workerCoordinates.add(game.getPlayers().get(1).getWorkerList().get(0).findPosition());
        workerCoordinates.add(game.getPlayers().get(1).getWorkerList().get(1).findPosition());

        //remove all Coordinates where a worker is placed
        for(Coordinate coordinate : workerCoordinates){
            System.out.println("###### coordinates of workers to be removed X: " + coordinate.getX()+ ", Y: " + coordinate.getY());
            allMoves2.remove(coordinate);
        }

        for(Coordinate coordinate : allMoves2){
            System.out.println("###### allMoves element - X: "+coordinate.getX() + ", Y: " + coordinate.getY());
        }

        System.out.println("\n###### MINOTAUR getPossibleMovesMinotaurOpponent FINISHED #####");

        return allMoves2;
    }

    public void checkAthenaCondition(Game game, Long godsPlayerId, Worker selectedWorker, List<Coordinate> allMoves2){
        List<ActionCommand> actionHistory = game.getActionHistory();
        //checking if other player's god is ATHENA and if one of his workers moved up in last move
        Player otherPlayer = null;
        for(Player player : game.getPlayers()){
            if (!player.getId().equals(godsPlayerId)){
                otherPlayer = player;
            }
        }

        if(otherPlayer == null){
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "other Player could not be identified. [getPossibleMoves() Artemis]");
        }


        if(otherPlayer.getGod().getName().equals("ATHENA")){
            //get the last Move action
            Move lastAthenaMove = null;
            int i = actionHistory.size()-1;
            for(int j=i;j>=0;j--){
                if(actionHistory.get(j).getPlayer().equals(otherPlayer)&& actionHistory.get(j).getClass().equals(Move.class)){
                    lastAthenaMove = (Move)actionHistory.get(j);
                    break;
                }
            }

            //check if the worker moved up
            if(lastAthenaMove != null){
                int originLevel = ((Move) lastAthenaMove).getOriginLevel();
                int destinationLevel = ((Move) lastAthenaMove).getDestinationLevel();

                //if opponent's worker moved up, currentPlayer's worker can't
                List<Coordinate> toRemove = new ArrayList<>();
                if(destinationLevel > originLevel) {
                    for (Coordinate coordinate : allMoves2) {
                        if(game.getField().getLevelOf(coordinate.getX(),coordinate.getY())>game.getField().getLevelOf(selectedWorker.findXPosition(),selectedWorker.findYPosition())){
                            toRemove.add(coordinate);
                        }
                    }
                    for(Coordinate coordinate: toRemove){
                        allMoves2.remove(coordinate);
                    }
                }
            }
        }
    }

}
