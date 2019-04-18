package ch.uzh.ifi.seal.soprafs19.entity;

import org.springframework.beans.factory.annotation.Autowired;

import javax.persistence.*;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

@Entity
public class Worker implements Serializable {

    @Id
    @GeneratedValue
    private long id;

    @Autowired
    public int x;
    @Autowired
    public int y;

    @ManyToOne
    private Player player;

    public void move(int x, int y){
        this.x = x; this.y = y;
    }

    public int getXPosition(){
        return this.x;
    }

    public int getYPosition(){
        return this.y;
    }


    public Coordinate getPosition(){
        return new Coordinate(this.x, this.y);
    }

    public List<Coordinate> getNeighbouringSpacesAsIntArray(){
        List<Coordinate> positions = new ArrayList<>();

        Coordinate coordinate1 = new Coordinate(this.getXPosition()+1, this.getYPosition()+0);
        Coordinate coordinate2 = new Coordinate(this.getXPosition()+0, this.getYPosition()+1);
        Coordinate coordinate3 = new Coordinate(this.getXPosition()+1, this.getYPosition()+1);
        Coordinate coordinate4 = new Coordinate(this.getXPosition()-1, this.getYPosition()-0);
        Coordinate coordinate5 = new Coordinate(this.getXPosition()-0, this.getYPosition()-1);
        Coordinate coordinate6 = new Coordinate(this.getXPosition()-1, this.getYPosition()-1);

        positions.add(coordinate1);
        positions.add(coordinate2);
        positions.add(coordinate3);
        positions.add(coordinate4);
        positions.add(coordinate5);
        positions.add(coordinate6);

        for(int i=6;i>=0;i--){
            if(positions.get(i).getX() < 0 || positions.get(i).getX() > 5 || positions.get(i).getY() < 0 || positions.get(i).getY() > 5){
                positions.remove(i);
            }
        }


        return positions;
    }


}
