package ch.uzh.ifi.seal.soprafs19.entity;

public class Worker extends Figure{



    public void move(int x, int y){
        this.x = x; this.y = y;
    }

    public int getXPosition(){
        return this.x;
    }

    public int getYPosition(){
        return this.y;
    }


}
