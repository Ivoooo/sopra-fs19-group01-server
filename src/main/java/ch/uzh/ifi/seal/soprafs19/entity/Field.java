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
        field.add(new Building(0,0, this.game));
        field.add(new Building(0,1, this.game));
        field.add(new Building(0,2, this.game));
        field.add(new Building(0,3, this.game));
        field.add(new Building(0,4, this.game));

        field.add(new Building(1,0, this.game));
        field.add(new Building(1,1, this.game));
        field.add(new Building(1,2, this.game));
        field.add(new Building(1,3, this.game));
        field.add(new Building(1,4, this.game));

        field.add(new Building(2,0, this.game));
        field.add(new Building(2,1, this.game));
        field.add(new Building(2,2, this.game));
        field.add(new Building(2,3, this.game));
        field.add(new Building(2,4, this.game));

        field.add(new Building(3,0, this.game));
        field.add(new Building(3,1, this.game));
        field.add(new Building(3,2, this.game));
        field.add(new Building(3,3, this.game));
        field.add(new Building(3,4, this.game));

        field.add(new Building(4,0, this.game));
        field.add(new Building(4,1, this.game));
        field.add(new Building(4,2, this.game));
        field.add(new Building(4,3, this.game));
        field.add(new Building(4,4, this.game));

    }


    /*private ArrayList<ArrayList<Building>> field = new ArrayList<>(){
        {
            add(new ArrayList<Building>(){
                {
                    add(new Building(0,0));
                    add(new Building(0,1));
                    add(new Building(0,2));
                    add(new Building(0,3));
                    add(new Building(0,4));
                };
            });
            add(new ArrayList<Building>(){
                {
                    add(new Building(1,0));
                    add(new Building(1,1));
                    add(new Building(1,2));
                    add(new Building(1,3));
                    add(new Building(1,4));
                };
            });
            add(new ArrayList<Building>(){
                {
                    add(new Building(2,0));
                    add(new Building(2,1));
                    add(new Building(2,2));
                    add(new Building(2,3));
                    add(new Building(2,4));
                };
            });
            add(new ArrayList<Building>(){
                {
                    add(new Building(3,0));
                    add(new Building(3,1));
                    add(new Building(3,2));
                    add(new Building(3,3));
                    add(new Building(3,4));
                };
            });
            add(new ArrayList<Building>(){
                {
                    add(new Building(4,0));
                    add(new Building(4,1));
                    add(new Building(4,2));
                    add(new Building(4,3));
                    add(new Building(4,4));
                };
            });
        }
    };*/


        /*{

        {new Building(0,0), new Building(0,1), new Building(0,2), new Building(0,3), new Building(0,4)},
        {new Building(1,0), new Building(1,1), new Building(1,2), new Building(1,3), new Building(1,4)},
        {new Building(2,0), new Building(2,1), new Building(2,2), new Building(2,3), new Building(2,4)},
        {new Building(3,0), new Building(3,1), new Building(3,2), new Building(3,3), new Building(3,4)},
        {new Building(4,0), new Building(4,1), new Building(4,2), new Building(4,3), new Building(4,4)}
    };*/


//    @OneToMany(mappedBy = "field")
//    private List<Worker> workers;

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
