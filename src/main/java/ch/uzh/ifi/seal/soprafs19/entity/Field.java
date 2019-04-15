package ch.uzh.ifi.seal.soprafs19.entity;
import javax.persistence.*;
import java.util.*;

@Entity
public class Field {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue
    private long id;

    @OneToMany(mappedBy = "row")
    private List<Row> field;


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

    public List<Row> getField() {
        return field;
    }

    public Integer getLevelOf(int x, int y){
        return field.get(x).getSpace(y).getLevel();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }
}
