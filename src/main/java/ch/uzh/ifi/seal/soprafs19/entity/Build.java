package ch.uzh.ifi.seal.soprafs19.entity;

import javax.persistence.Entity;

@Entity
public class Build extends ActionCommand {
    private int destinationX;
    private int destinationY;

    // constructor
    public Build(int x, int y){
        destinationX = x;
        destinationY = y;
    }

    public Build(){}


    //getters
    public int getDestinationX() {
        return destinationX;
    }

    public int getDestinationY() {
        return destinationY;
    }


}
