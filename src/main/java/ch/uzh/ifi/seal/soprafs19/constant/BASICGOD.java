package ch.uzh.ifi.seal.soprafs19.constant;
import ch.uzh.ifi.seal.soprafs19.entity.*;
import com.fasterxml.jackson.annotation.JsonIgnore;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import java.util.List;

@Entity
public class BASICGOD extends God{

    @Id
    @GeneratedValue
    @JsonIgnore
    private Long id;

    @Column
    private String name = "BASICGOD";

    public BASICGOD(Player player){
        this.setPlayer(player);
    }

    public BASICGOD(){}

    @Override
    public List<Coordinate> getPossibleMoves(Game game, Worker selectedWorker) {
        Field field = game.getField();

        List<Coordinate> allMoves = selectedWorker.findNeighbouringSpaces();

        // remove all Neighbouring Buildings which are too high
        for(Coordinate coordinate : allMoves){
            if(field.getLevelOf(coordinate.getX(), coordinate.getY())  > field.getLevelOf(selectedWorker.findXPosition(),selectedWorker.findYPosition())){
                allMoves.remove(coordinate);
            }
        }

        return allMoves;
    }

    @Override
    public List<Coordinate> getPossibleBuilds(Game game, Worker selectedWorker) {
        Field field = game.getField();

        List<Coordinate> allMoves = selectedWorker.findNeighbouringSpaces();

        // remove all Neighbouring Buildings which are blocked
        for(Coordinate coordinate : allMoves){
            if(field.getBuilding(coordinate.getX(), coordinate.getY()).isBlocked()){
                allMoves.remove(coordinate);
            }
        }

        return null;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }
}
