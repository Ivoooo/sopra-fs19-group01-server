package ch.uzh.ifi.seal.soprafs19.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import java.util.List;

@Entity
public class PAN extends God {
    @Id
    @GeneratedValue
    @JsonIgnore
    private Long id;

    @Column
    private String name = "PAN";

    public PAN(Player player){
        this.setPlayer(player);
    }

    public PAN(){}

    @Override
    public Game findLegalActionsAtBeginning(Game game){
        game.getLegalActions().removeAll(game.getLegalActions());
        game.addToLegalActions("MOVE");
        return game;
    }
    @Override
    public Game findLegalActionsAfterMove(Game game){
        game.getLegalActions().removeAll(game.getLegalActions());
        game.addToLegalActions("BUILD");
        return game;
    }
    @Override
    public Game findLegalActionsAfterBuild(Game game){
        game.getLegalActions().removeAll(game.getLegalActions());
        game.addToLegalActions("FINISH");
        return game;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }
}
