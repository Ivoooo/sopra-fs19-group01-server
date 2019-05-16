package ch.uzh.ifi.seal.soprafs19.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import java.util.ArrayList;
import java.util.List;

@Entity
public class HEPHAESTUS extends God{
    @Id
    @GeneratedValue
    @JsonIgnore
    private Long id;

    @Column
    private String name = "HEPHAESTUS";

    public HEPHAESTUS(Player player){
        this.setPlayer(player);
    }

    public HEPHAESTUS(){}

    @Override
    public Long getId(){
        return this.id;
    }
    @Override
    public String getName(){
        return this.name;
    }


    @Override
    public List<Coordinate> getPossibleBuilds(Game game, Worker worker){
        List<Coordinate> allMoves2 = new ArrayList<>();
        ActionCommand lastCommand = game.findLastCommand();

        if(lastCommand instanceof Build && lastCommand.getPlayer().equals(this.getPlayer())){
            allMoves2.add(new Coordinate(((Build) lastCommand).getDestinationX(),((Build) lastCommand).getDestinationY()));
        }else {
            allMoves2 = this.getPossibleBuildsBasic(game,worker);
        }
        return allMoves2;
    }

    @Override
    public Game findLegalActionsAfterBuild(Game game){
        game.getLegalActions().removeAll(game.getLegalActions());
        ActionCommand lastCommand = game.findLastCommand();

        if(lastCommand instanceof Build && lastCommand.getPlayer().equals(this.getPlayer())){ // if player has just built (necessary)
            if(game.getActionHistory().size() > 1) { // is there a possibility that the player has built 2 times
                ActionCommand beforeLastCommand = game.getActionHistory().get(game.getActionHistory().size() - 2);
                // has player built 2 times
                if (beforeLastCommand instanceof Build && beforeLastCommand.getPlayer().equals(this.getPlayer())) {
                    game.addToLegalActions(constFinish);
                }
                //case player could build a second time but he cannot build a dome or cannot build onto blocked
                else if(game.getField().getLevelOf(((Build) lastCommand).getDestinationX(),((Build) lastCommand).getDestinationY()) > 2 || game.getField().getBuilding(((Build) lastCommand).getDestinationX(),((Build) lastCommand).getDestinationY()).isBlocked()) {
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
}
