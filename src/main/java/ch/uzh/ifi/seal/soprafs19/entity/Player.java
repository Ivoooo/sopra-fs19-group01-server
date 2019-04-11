package ch.uzh.ifi.seal.soprafs19.entity;

import ch.uzh.ifi.seal.soprafs19.constant.God;
import ch.uzh.ifi.seal.soprafs19.service.ActionService;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import java.io.Serializable;

@Entity
public class Player implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue
    private long id;

    @Column
    private String token;

    @Column
    private God god;

    public Worker selectedWorker;

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public void createMoveObject(int x, int y){
        Move move = new Move(this, x, y);
        ActionService service = new ActionService(move);
    }

    public void createBuildObject(int x, int y){
        Building building = new Building(); // create a building
        Build build = new Build(building, x, y);
    }

    public long getId() {
        return id;
    }

    public God getGod() {
        return god;
    }

    public Worker getSelectedWorker() {
        return selectedWorker;
    }

    public void setId(long id) {
        this.id = id;
    }

    public void setGod(God god) {
        this.god = god;
    }

    public void setSelectedWorker(Worker selectedWorker) {
        this.selectedWorker = selectedWorker;
    }
}
