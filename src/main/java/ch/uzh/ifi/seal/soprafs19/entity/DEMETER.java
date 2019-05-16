package ch.uzh.ifi.seal.soprafs19.entity;
import com.fasterxml.jackson.annotation.JsonIgnore;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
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


    @Override //TODO: check if second build is with same worker
    public List<Coordinate> getPossibleBuilds(Game game, Worker selectedWorker) {

        //basic possible moves
        List<Coordinate> allMoves2 = this.getPossibleBuildsBasic(game,selectedWorker);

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
                    game.addToLegalActions(constFinish);
                }
                else {
                    game.addToLegalActions(constBuild);
                    game.addToLegalActions(constFinish);
                }
            }
            if(game.getActionHistory().size() <= 1) {
                game.addToLegalActions(constBuild);
                game.addToLegalActions(constFinish);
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
