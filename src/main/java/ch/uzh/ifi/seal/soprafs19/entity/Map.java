package ch.uzh.ifi.seal.soprafs19.entity;

import javax.persistence.Entity;
import java.util.*;

@Entity
public class Map {

    private int[][] map = new int[5][5];
    private List<Worker> workers;
    private List<Building> buildings;

}
