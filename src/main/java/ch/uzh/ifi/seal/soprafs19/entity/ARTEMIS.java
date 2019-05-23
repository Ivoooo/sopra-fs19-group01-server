package ch.uzh.ifi.seal.soprafs19.entity;
import com.fasterxml.jackson.annotation.JsonIgnore;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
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
        else{
            return allMoves2;
        }
    }
    
    @Override
    public Game findLegalActionsAfterMove(Game game){
        if(!game.getLegalActions().isEmpty()){
            game.getLegalActions().clear();
        }
        ActionCommand lastCommand = game.findLastCommand();

        if(lastCommand instanceof Move && lastCommand.getPlayer().equals(this.getPlayer())){ // if player has just moved (necessary)
            if(game.getActionHistory().size() > 1) { // is there a possibility that the player has moved 2 times
                ActionCommand beforeLastCommand = game.getActionHistory().get(game.getActionHistory().size() - 2);
                // has player moved 2 times
                if (beforeLastCommand instanceof Move && beforeLastCommand.getPlayer().equals(this.getPlayer())) {
                    game.addToLegalActions(constBuild);
                }
                else {
                    game.addToLegalActions(constMove);
                    game.addToLegalActions(constBuild);
                }
            }
            if(game.getActionHistory().size() <= 1) {
                game.addToLegalActions(constMove);
                game.addToLegalActions(constBuild);
            }
        }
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
