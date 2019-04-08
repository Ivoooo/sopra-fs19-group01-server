package ch.uzh.ifi.seal.soprafs19.entity;

public class Building extends Figure {
    private int level = 0;
    private boolean blocked = false;

    public void levelUp(){
        this.level += 1;
    }

    // method to use when a building is created and set
    public void setBuilding(int x, int y){
        this.x = x; this.y = y; this.levelUp();
    }

    public int getXPosition(){
        return this.x;
    }

    public int getYPosition(){
        return this.y;
    }
}
