package ch.uzh.ifi.seal.soprafs19.entity;

import javax.persistence.*;

@Entity
public class Worker extends Figure{

    @Id
    @GeneratedValue
    private long id;

    @ManyToOne(fetch = FetchType.EAGER)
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


}
