package ch.uzh.ifi.seal.soprafs19.entity;

import org.springframework.beans.factory.annotation.Autowired;

import javax.persistence.*;
import java.util.*;

@Entity
public class Field {

    @Id
    @GeneratedValue
    private Long id;

    @Autowired
    private Building[][] field = new Building[5][5];

//    @OneToMany(mappedBy = "field")
//    private List<Worker> workers;

    @OneToMany(mappedBy = "field")
    private List<Building> buildings;

}
