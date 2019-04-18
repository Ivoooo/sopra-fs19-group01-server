package ch.uzh.ifi.seal.soprafs19.entity;
import com.fasterxml.jackson.annotation.JsonIgnore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import javax.persistence.*;
import java.awt.*;
import java.util.*;
import java.util.List;

@Entity
public class Field {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue
    private long id;

    @OneToMany(mappedBy = "field")
    private List<Building> field;

    @OneToOne
    @JsonIgnore
    private Game game;

    @Autowired
    public void fieldConstructor(){
        field.add(new Building(0,0));
        field.add(new Building(0,1));
        field.add(new Building(0,2));
        field.add(new Building(0,3));
        field.add(new Building(0,4));

        field.add(new Building(1,0));
        field.add(new Building(1,1));
        field.add(new Building(1,2));
        field.add(new Building(1,3));
        field.add(new Building(1,4));

        field.add(new Building(2,0));
        field.add(new Building(2,1));
        field.add(new Building(2,2));
        field.add(new Building(2,3));
        field.add(new Building(2,4));

        field.add(new Building(3,0));
        field.add(new Building(3,1));
        field.add(new Building(3,2));
        field.add(new Building(3,3));
        field.add(new Building(3,4));

        field.add(new Building(4,0));
        field.add(new Building(4,1));
        field.add(new Building(4,2));
        field.add(new Building(4,3));
        field.add(new Building(4,4));
    }

    public List<Building> getField() {
        return field;
    }

    public Integer getLevelOf(int x, int y){
        for (Building building : field){
            if (building.getXPosition() == x && building.getYPosition() == y){
                return building.getLevel();
            }
        }
        throw new ResponseStatusException(HttpStatus.NOT_FOUND, "building with given (x,y) was not found! [getLevelOf()]");
    }

    public Building getBuilding(int x, int y){
        for (Building building : field){
            if (building.getXPosition() == x && building.getYPosition() == y){
                return building;
            }
        }
        throw new ResponseStatusException(HttpStatus.NOT_FOUND, "building with given (x,y) was not found! [getLevelOf()]");
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Game getGame() {
        return game;
    }

    public void setGame(Game game) {
        this.game = game;
    }
}
