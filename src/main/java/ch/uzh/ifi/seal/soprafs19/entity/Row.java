package ch.uzh.ifi.seal.soprafs19.entity;

import javax.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
public class Row {

    @Id
    @GeneratedValue
    private Long id;

    @OneToMany(mappedBy = "row")
    private List<Building> row;

    @ManyToOne
    private Field field;

    public List<Building> getRow() {
        return row;
    }

    public Building getSpace(int y){
        return row.get(y);
    }


}
