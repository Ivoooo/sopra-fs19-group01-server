package ch.uzh.ifi.seal.soprafs19.constant;

import ch.uzh.ifi.seal.soprafs19.entity.*;
import com.fasterxml.jackson.annotation.JsonIgnore;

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
        /*Field field = game.getField();

        List<Coordinate> allMoves = selectedWorker.findNeighbouringSpaces();

        // remove all Neighbouring Buildings which are too high
        System.out.println("####### size of allMoves list: " + allMoves.size());
        List<Coordinate> allMoves2 = new ArrayList<>();
        for(Coordinate coordinate : allMoves){
            System.out.println("##### coordinate: "+coordinate);
            if(field.getLevelOf(coordinate.getX(), coordinate.getY())  <= 1+ field.getLevelOf(selectedWorker.findXPosition(),selectedWorker.findYPosition())){
                allMoves2.add(coordinate);
            }
        }

        return allMoves2;*/
        return null;
    }

    @Override
    public List<Coordinate> getPossibleBuilds(Game game, Worker selectedWorker) {
        /*Field field = game.getField();

        List<Coordinate> allMoves = selectedWorker.findNeighbouringSpaces();
        List<Coordinate> allMoves2 = new ArrayList<>();
        // remove all Neighbouring Buildings which are blocked
        for(Coordinate coordinate : allMoves){
            if(!field.getBuilding(coordinate.getX(), coordinate.getY()).isBlocked()){
                allMoves2.add(coordinate);
            }
        }
        return allMoves2;*/
        return null;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }
}
