package ch.uzh.ifi.seal.soprafs19.entity;
import com.fasterxml.jackson.annotation.JsonIgnore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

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

    @Autowired
    public int x;
    @Autowired
    public int y;

    @ManyToOne(fetch = FetchType.EAGER)
    @JsonIgnore
    private Field field;


    public void levelUp(){
        if (blocked){
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Building is blocked. Coordinates X:"+x+", Y: "+y);
        }else {this.level += 1;}

        if(level == 4){
            blocked = true;
        }
    }

    // method to use when a building is created and set
    public Building(int x, int y){
        this.x = x; this.y = y;
    }

    public Building(){} // dummy constructor needed! DO NOT DELETE!

    public int findXPosition(){
        return this.x;
    }

    public int findYPosition(){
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

    public Field getField() {
        return field;
    }

    public void setField(Field field) {
        this.field = field;
    }
}
