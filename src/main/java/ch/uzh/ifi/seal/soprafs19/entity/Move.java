package ch.uzh.ifi.seal.soprafs19.entity;

import javax.persistence.Entity;

@Entity
public class Move extends ActionCommand{
    private int originX;
    private int originY;
    private int originLevel;
    private int destinationX;
    private int destinationY;
    private int destinationLevel;

    //constructor
    public Move(Player playedBy, int dx, int dy, int ox, int oy, int originLevel, int destinationLevel){
        this.destinationX = dx;
        this.destinationY = dy;
        this.originX = ox;
        this.originY = oy;
        this.player = playedBy;
        this.originLevel=originLevel;
        this.destinationLevel = destinationLevel;
    }

    public Move(){}

    public int getDestinationX() {
        return destinationX;
    }

    public int getOriginLevel() {
        return originLevel;
    }

    public void setOriginLevel(int originLevel) {
        this.originLevel = originLevel;
    }

    public int getDestinationLevel() {
        return destinationLevel;
    }

    public void setDestinationLevel(int destinationLevel) {
        this.destinationLevel = destinationLevel;
    }

    public int getDestinationY() {
        return destinationY;
    }

    public int getOriginX() {
        return originX;
    }

    public int getOriginY() {
        return originY;
    }

    public void setOriginX(int originX){
        this.originX = originX;
    }

    public void setOriginY(int originY){
        this.originY = originY;
    }

    public void setDestinationX(int destinationX) {
        this.destinationX = destinationX;
    }

    public void setDestinationY(int destinationY) {
        this.destinationY = destinationY;
    }

}
