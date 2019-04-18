package ch.uzh.ifi.seal.soprafs19.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import org.springframework.beans.factory.annotation.Autowired;

import javax.persistence.*;
import java.io.Serializable;

@Entity
public class Building implements Serializable {

    @Id
    @GeneratedValue
    private long id;

    @Column
    private int level = 0;
    @Column
    private boolean blocked = false;

    @ManyToOne
    @JsonIgnore
    private Field field;


    @Autowired
    public int x;
    @Autowired
    public int y;


    public void levelUp(){
        this.level += 1;
    }

    // method to use when a building is created and set
    public Building(int x, int y, Game game){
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
