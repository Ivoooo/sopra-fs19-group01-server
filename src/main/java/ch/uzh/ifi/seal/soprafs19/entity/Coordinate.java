package ch.uzh.ifi.seal.soprafs19.entity;

import java.util.List;

public class Coordinate {

    private int x;
    private int y;

    private List<Coordinate> directNeighbours;

    public Coordinate(int x, int y){
        this.setX(x);
        this.setY(y);
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    public void setX(int x){
        this.x = x;
    }
    public void setY(int y){
        this.y = y;
    }

    @Override
    public boolean equals(Object o){
        if (o == this){
            return true;
        }
        if (!(o instanceof Coordinate)) {
            return false;
        }
        Coordinate coordinate = (Coordinate) o;
        return (this.getX() == coordinate.getX() && this.getY() == coordinate.getY());
    }
    @Override
    public native int hashCode();

}
