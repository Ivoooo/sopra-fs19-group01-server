package ch.uzh.ifi.seal.soprafs19.entity;
import com.fasterxml.jackson.annotation.JsonIgnore;

import javax.persistence.*;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

@Entity
public class Worker implements Serializable {

    @Id
    @GeneratedValue
    private long id;

    @Column
    private int x;

    @Column
    private int y;

    @JsonIgnore
    @ManyToMany
    private List<Player> players = new ArrayList<>();

    public void move(int x, int y){
        this.setX(x);
        this.setY(y);
    }

    public int findXPosition(){
        return this.x;
    }

    public int findYPosition(){
        return this.y;
    }

    public Coordinate findPosition(){
        return new Coordinate(this.x, this.y);
    }

    public List<Coordinate> findNeighbouringSpaces(){
        List<Coordinate> positions = new ArrayList<>();

        Coordinate coordinate1 = new Coordinate(this.findXPosition()+1, this.findYPosition()+0);
        Coordinate coordinate2 = new Coordinate(this.findXPosition()+0, this.findYPosition()+1);
        Coordinate coordinate3 = new Coordinate(this.findXPosition()+1, this.findYPosition()+1);
        Coordinate coordinate4 = new Coordinate(this.findXPosition()-1, this.findYPosition()-0);
        Coordinate coordinate5 = new Coordinate(this.findXPosition()-0, this.findYPosition()-1);
        Coordinate coordinate6 = new Coordinate(this.findXPosition()-1, this.findYPosition()-1);
        Coordinate coordinate7 = new Coordinate(this.findXPosition()+1, this.findYPosition()-1);
        Coordinate coordinate8 = new Coordinate(this.findXPosition()-1, this.findYPosition()+1);

        positions.add(coordinate1);
        positions.add(coordinate2);
        positions.add(coordinate3);
        positions.add(coordinate4);
        positions.add(coordinate5);
        positions.add(coordinate6);
        positions.add(coordinate7);
        positions.add(coordinate8);

        //remove Coordinates outside the field
        for(int i=7;i>=0;i--){
            if(positions.get(i).getX() < 0 || positions.get(i).getX() > 4 || positions.get(i).getY() < 0 || positions.get(i).getY() > 4){
                positions.remove(i);
            }
        }
        return positions;
    }

    public List<Player> findPlayer() {
        return players;
    }

    public int getX() {
        return x;
    }

    public void setX(int x) {
        this.x = x;
    }

    public int getY() {
        return y;
    }

    public void setY(int y) {
        this.y = y;
    }

    public void addToPlayers(Player player){
        this.players.add(player);
    }

    public void setPlayer(List<Player> players) {
        this.players = players;
    }

    public long getId() {
        return id;
    }
}
