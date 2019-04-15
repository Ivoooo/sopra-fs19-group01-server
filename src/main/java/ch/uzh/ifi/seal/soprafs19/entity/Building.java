package ch.uzh.ifi.seal.soprafs19.entity;

import org.springframework.beans.factory.annotation.Autowired;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.ManyToOne;

@Entity
public class Building extends Figure {

    @Column
    private int level = 0;
    @Column
    private boolean blocked = false;

    @ManyToOne(fetch = FetchType.EAGER)
    private Row row;



    public void levelUp(){
        this.level += 1;
    }

    // method to use when a building is created and set
    public Building(int x, int y){
        this.x = x; this.y = y;
    }


    public int getXPosition(){
        return this.x;
    }

    public int getYPosition(){
        return this.y;
    }

    public int getLevel() {
        return level;
    }

    public boolean isBlocked() {
        return blocked;
    }

    public void setLevel(int level) {
        this.level = level;
    } //not sure if needed, since we have levelUp() and default value = 0

    public void setBlocked(boolean blocked) {
        this.blocked = blocked;
    }
}
