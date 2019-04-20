package ch.uzh.ifi.seal.soprafs19.entity;
import ch.uzh.ifi.seal.soprafs19.repository.BuildingRepository;
import com.fasterxml.jackson.annotation.JsonIgnore;
import org.hibernate.annotations.Fetch;
import org.hibernate.annotations.FetchMode;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import javax.persistence.*;
import java.util.*;
import java.util.List;

@Entity
public class Field {

    private static final long serialVersionUID = 1L;



    @Id
    @GeneratedValue
    private long ide;


    @ElementCollection
    @Fetch(value = FetchMode.SUBSELECT)
    private List<Building> field;

    @OneToOne
    @JsonIgnore
    private Game game;


    public void fieldConstructor(){
        List<Building> temporary = new ArrayList<Building>();
        temporary.add(new Building(0,0));
        temporary.add(new Building(0,1));
        temporary.add(new Building(0,2));
        temporary.add(new Building(0,3));
        temporary.add(new Building(0,4));

        temporary.add(new Building(1,0));
        temporary.add(new Building(1,1));
        temporary.add(new Building(1,2));
        temporary.add(new Building(1,3));
        temporary.add(new Building(1,4));

        temporary.add(new Building(2,0));
        temporary.add(new Building(2,1));
        temporary.add(new Building(2,2));
        temporary.add(new Building(2,3));
        temporary.add(new Building(2,4));

        temporary.add(new Building(3,0));
        temporary.add(new Building(3,1));
        temporary.add(new Building(3,2));
        temporary.add(new Building(3,3));
        temporary.add(new Building(3,4));

        temporary.add(new Building(4,0));
        temporary.add(new Building(4,1));
        temporary.add(new Building(4,2));
        temporary.add(new Building(4,3));
        temporary.add(new Building(4,4));

        this.setField(temporary);
    }

    public List<Building> getField() {
        return field;
    }

    public Integer getLevelOf(int x, int y){
        for (Building building : field){
            if (building.findXPosition() == x && building.findYPosition() == y){
                return building.getLevel();
            }
        }
        throw new ResponseStatusException(HttpStatus.NOT_FOUND, "building with given (x,y) was not found! [getLevelOf()]");
    }

    public Building getBuilding(int x, int y){
        for (Building building : field){
            if (building.findXPosition() == x && building.findYPosition() == y){
                return building;
            }
        }
        throw new ResponseStatusException(HttpStatus.NOT_FOUND, "building with given (x,y) was not found! [getLevelOf()]");
    }

    public Long getIde() {
        return ide;
    }

    public void setIde(Long ide) {
        this.ide = ide;
    }

    public Game getGame() {
        return game;
    }

    public void setGame(Game game) {
        this.game = game;
    }

    public void setField(List<Building> field) {
        this.field = field;
    }


}
