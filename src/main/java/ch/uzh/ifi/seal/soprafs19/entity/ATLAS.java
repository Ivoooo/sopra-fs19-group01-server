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
public class ATLAS extends God{

    @Id
    @GeneratedValue
    @JsonIgnore
    private Long id;

    @Column
    private String name = "ATLAS";

    public ATLAS(Player player){
        this.setPlayer(player);
    }

    public ATLAS(){}

    @Override
    public List<Coordinate> getPossibleMoves(Game game, Worker selectedWorker) {
        //basic possible moves
        List<Coordinate> allMoves2 = this.getPossibleMovesBasic(game, selectedWorker);

        //check athena condition
        this.checkAthenaCondition(game,this.getPlayer().getId(),selectedWorker,allMoves2);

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
    @Override
    public Long getId(){
        return this.id;
    }
    @Override
    public String getName(){
        return this.name;
    }
}
