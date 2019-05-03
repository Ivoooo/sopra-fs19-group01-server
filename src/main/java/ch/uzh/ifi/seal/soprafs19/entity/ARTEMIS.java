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
public class ARTEMIS extends God {
    @Id
    @GeneratedValue
    @JsonIgnore
    private Long id;

    @Column
    private String name = "ARTEMIS";

    public ARTEMIS(Player player){
        this.setPlayer(player);
    }

    public ARTEMIS(){}

    @Override
    public List<Coordinate> getPossibleMoves(Game game, Worker selectedWorker) {

        //standard possible moves
        List<Coordinate> allMoves2 = this.getPossibleMovesBasic(game,selectedWorker);

        //check Athena condition
        this.checkAthenaCondition(game,this.getPlayer().getId(),selectedWorker,allMoves2);


        ActionCommand lastCommand = game.findLastCommand();

        //if last action was a move from current player
        if(lastCommand instanceof Move && lastCommand.getPlayer().equals(this.getPlayer())){
            int originX = ((Move) lastCommand).getOriginX();
            int originY = ((Move) lastCommand).getOriginY();

            //remove Coordinate of the initial field
            Coordinate coordinate = new Coordinate(originX,originY);
            allMoves2.remove(coordinate);
            return allMoves2;
        }
        //if player hasn't moved yet
        else{return allMoves2;}

        /*
        //if last action was a move from current player
        if(actionHistory.size()!= 0 && actionHistory.get(actionHistory.size()-1).getClass().equals(Move.class) && actionHistory.get(actionHistory.size()-1).getPlayer().equals(this.getPlayer())){
            int originX = ((Move)actionHistory.get(actionHistory.size()-1)).getOriginX();
            int originY = ((Move)actionHistory.get(actionHistory.size()-1)).getOriginY();

            //remove Coordinate of the initial field
            Coordinate coordinate = new Coordinate(originX,originY);
            allMoves2.remove(coordinate);
            return allMoves2;

            /* variation which checks whether same worker is used for the optional move
            Long lastUsedWorker=null;
            int destinationX =  ((Move) actionHistory.get(actionHistory.size()-1)).getDestinationX();
            int destinationY = ((Move) actionHistory.get(actionHistory.size()-1)).getDestinationY();
            for (Worker sameWorker: this.getPlayer().getWorkerList()) {
                if(sameWorker.findXPosition()==destinationX && sameWorker.findYPosition()==destinationY){
                    lastUsedWorker = sameWorker.getId();
                }
            }

            //validate that currentPlayer uses the same worker
            if(lastUsedWorker == selectedWorker.getId()){
                 int originX = ((Move)actionHistory.get(actionHistory.size()-1)).getOriginX();
                 int originY = ((Move)actionHistory.get(actionHistory.size()-1)).getOriginY();

                 //remove Coordinate of the initial field
                 Coordinate coordinate = new Coordinate(originX,originY);
                 allMoves2.remove(coordinate);
                 return allMoves2;
            }
            else{//not same worker
                allMoves2.clear();
                return allMoves2;}*/
        //}
        // if player hasn't moved yet
        //else{return allMoves2;}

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
        ActionCommand lastCommand = game.findLastCommand();

        if(lastCommand instanceof Move && lastCommand.getPlayer().equals(this.getPlayer())){ // if player has just moved (necessary)
            if(game.getActionHistory().size() > 1) { // is there a possibility that the player has moved 2 times
                ActionCommand beforeLastCommand = game.getActionHistory().get(game.getActionHistory().size() - 2);
                // has player moved 2 times
                if (beforeLastCommand instanceof Move && beforeLastCommand.getPlayer().equals(this.getPlayer())) {
                    game.addToLegalActions("BUILD");
                }
                else {
                    game.addToLegalActions("MOVE");game.addToLegalActions("BUILD");
                }
            }
            if(game.getActionHistory().size() <= 1) {
                game.addToLegalActions("MOVE");game.addToLegalActions("BUILD");
            }
        }
        return game;
    }

    @Override
    public Game findLegalActionsAfterBuild(Game game){
        if(!game.getLegalActions().isEmpty()){game.getLegalActions().clear();}
        game.getLegalActions().add("FINISH");
        return game;
    }

    @Override
    public Long getId(){
        return this.id;
    }
    @Override
    public String getName(){
        return this.name;
    }
}
