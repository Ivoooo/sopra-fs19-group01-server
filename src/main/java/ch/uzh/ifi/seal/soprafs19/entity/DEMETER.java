package ch.uzh.ifi.seal.soprafs19.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import java.util.ArrayList;
import java.util.List;

@Entity
public class DEMETER extends God{
    @Id
    @GeneratedValue
    @JsonIgnore
    private Long id;

    @Column
    private String name = "DEMETER";

    public DEMETER(Player player){this.setPlayer(player);}

    public DEMETER(){}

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

        List<ActionCommand> actionHistory = game.getActionHistory();
        //checking if other player's god is ATHENA and if one of his workers moved up in last move
        Player otherPlayer = null;
        for(Player player : game.getPlayers()){
            if (!player.getId().equals(this.getPlayer().getId())){
                otherPlayer = player;
            }
        }

        if(otherPlayer == null){
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "other Player could not be identified. [getPossibleMoves() Demeter]");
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
                        if(field.getLevelOf(coordinate.getX(),coordinate.getY())>field.getLevelOf(selectedWorker.findXPosition(),selectedWorker.findYPosition())){
                            toRemove.add(coordinate);
                        }
                    }
                    for(Coordinate coordinate: toRemove){
                        allMoves2.remove(coordinate);
                    }
                }
            }
        }

        return allMoves2;
    }

    @Override //TODO: check if second build is with same worker
    public List<Coordinate> getPossibleBuilds(Game game, Worker selectedWorker) {
        Field field = game.getField();
        List<Coordinate> allMoves = selectedWorker.findNeighbouringSpaces();
        List<Coordinate> allMoves2 = new ArrayList<>();

        // remove all Neighbouring Buildings which are blocked
        for (Coordinate coordinate : allMoves) {
            if (!field.getBuilding(coordinate.getX(), coordinate.getY()).isBlocked()) {
                allMoves2.add(coordinate);
            }
        }
        List<Coordinate> workerCoordinates = new ArrayList<>();
        workerCoordinates.add(game.getPlayers().get(0).getWorkerList().get(0).findPosition());
        workerCoordinates.add(game.getPlayers().get(0).getWorkerList().get(1).findPosition());
        workerCoordinates.add(game.getPlayers().get(1).getWorkerList().get(0).findPosition());
        workerCoordinates.add(game.getPlayers().get(1).getWorkerList().get(1).findPosition());


        //remove all Coordinates where a worker is placed
        for (Coordinate coordinate : workerCoordinates) {
            allMoves2.remove(coordinate);
        }
        List<ActionCommand> actionHistory = game.getActionHistory();
        ActionCommand lastCommand = game.findLastCommand();

        if(lastCommand.getPlayer().equals(this.getPlayer()) && lastCommand instanceof Build){
            int x = ((Build) lastCommand).getDestinationX();
            int y = ((Build) lastCommand).getDestinationY();

            //remove coordinate of last field build on
            Coordinate toRemoveCoordinate = new Coordinate(x, y);
            allMoves2.remove(toRemoveCoordinate);
            return allMoves2;
        }
        else{return allMoves2;}

        /*
        //if DEMETER has built once
        if(actionHistory.size()!= 0 && actionHistory.get(actionHistory.size()-1).getPlayer().equals(this.getPlayer())&& actionHistory.get(actionHistory.size()-1).getClass().equals(Build.class)){
            int x = ((Build)actionHistory.get(actionHistory.size()-1)).getDestinationX();
            int y = ((Build) actionHistory.get(actionHistory.size()-1)).getDestinationY();

            //remove coordinate of last field build on
            Coordinate toRemoveCoordinate = new Coordinate(x, y);
            allMoves2.remove(toRemoveCoordinate);
            return allMoves2;
        }
        else{return allMoves2;}
        */

        //can only build twice, second build is optional AND checks if same worker is used again
        /*//check if DEMETER has not built yet
        if(actionHistory.size()==0 || !actionHistory.get(actionHistory.size()-1).getClass().equals(Build.class)){
            return allMoves2;
        }

        if(actionHistory.get(actionHistory.size()-1).getPlayer().equals(this.getPlayer())&& actionHistory.get(actionHistory.size()-2).getPlayer().equals(this.getPlayer())&& actionHistory.get(actionHistory.size()-1).getClass().equals(Build.class) && actionHistory.get(actionHistory.size()-2).getClass().equals(Move.class)){
            Long lastUsedWorker=null;
            int destinationX =  ((Move) actionHistory.get(actionHistory.size()-2)).getDestinationX();
            int destinationY = ((Move) actionHistory.get(actionHistory.size()-2)).getDestinationY();
            for (Worker sameWorker: this.getPlayer().getWorkerList()) {
                if(sameWorker.findXPosition()==destinationX && sameWorker.findYPosition()==destinationY){
                    lastUsedWorker = sameWorker.getId();
                }
            }

            //validate that currentPlayer uses the same worker
            if(lastUsedWorker == selectedWorker.getId()){
                int x = ((Build)actionHistory.get(actionHistory.size()-1)).getDestinationX();
                int y = ((Build) actionHistory.get(actionHistory.size()-1)).getDestinationY();

                //remove coordinate of last field build on
                Coordinate toRemoveCoordinate = new Coordinate(x, y);
                allMoves2.remove(toRemoveCoordinate);
                return allMoves2;
            }
            else{//not same worker
                allMoves2.clear();
                return allMoves2;}
        }
        //building more than 2x not allowed
        else {
            allMoves2.clear();
            return allMoves2;
        }*/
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
        ActionCommand lastCommand = game.findLastCommand();

        if(lastCommand instanceof Build && lastCommand.getPlayer().equals(this.getPlayer())){ // if player has just built (necessary)
            if(game.getActionHistory().size() > 1) { // is there a possibility that the player has built 2 times
                ActionCommand beforeLastCommand = game.getActionHistory().get(game.getActionHistory().size() - 2);
                // has player built 2 times
                if (beforeLastCommand instanceof Build && beforeLastCommand.getPlayer().equals(this.getPlayer())) {
                    game.addToLegalActions("FINISH");
                }
                else {
                    game.addToLegalActions("BUILD");game.addToLegalActions("FINISH");
                }
            }
            if(game.getActionHistory().size() <= 1) {
                game.addToLegalActions("BUILD");game.addToLegalActions("FINISH");
            }
        }
        return game;
    }

    public Long getId() {return id;}

    public String getName() {return name;}

}
