package ch.uzh.ifi.seal.soprafs19.entity;
import javax.persistence.*;
import java.util.*;

@Entity
public class Field {

    @Id
    @GeneratedValue
    private Long id;


    private Building[][] field = new Building[][]
    {
        {new Building(0,0), new Building(0,1), new Building(0,2), new Building(0,3), new Building(0,4)},
        {new Building(1,0), new Building(1,1), new Building(1,2), new Building(1,3), new Building(1,4)},
        {new Building(2,0), new Building(2,1), new Building(2,2), new Building(2,3), new Building(2,4)},
        {new Building(3,0), new Building(3,1), new Building(3,2), new Building(3,3), new Building(3,4)},
        {new Building(4,0), new Building(4,1), new Building(4,2), new Building(4,3), new Building(4,4)}
    };


//    @OneToMany(mappedBy = "field")
//    private List<Worker> workers;

    @OneToMany(mappedBy = "field")
    private List<Building> buildings;

    public Building[][] getField() {
        return field;
    }

    public Integer getLevelOf(int x, int y){
        return field[x][y].getLevel();
    }
}
