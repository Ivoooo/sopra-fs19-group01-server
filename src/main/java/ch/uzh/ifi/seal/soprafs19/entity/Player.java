package ch.uzh.ifi.seal.soprafs19.entity;
import ch.uzh.ifi.seal.soprafs19.constant.God;
import org.hibernate.annotations.Proxy;

import javax.persistence.*;
import java.io.Serializable;
import java.util.List;

//@Proxy(lazy=false)
@Entity
public class Player implements Serializable {

    @Id
    private Long id;

    @Column
    private String token;

    @ManyToOne(fetch = FetchType.EAGER)
    private Game game;

    @Column
    private God god;

    @Column
    public Worker selectedWorker;

    @OneToMany(mappedBy = "player", fetch = FetchType.EAGER)
    private List<Worker> workerList;

    //default constructor
    public Player(){}

    //public Player(String token){this.token = token;}

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public void createMoveObject(int x, int y){
        Move move = new Move(this, x, y);
        move.execute();
        //ActionService service = new ActionService(move); TODO: get rid of ActionService! direct invocation through player
    }

    public void createBuildObject(int x, int y){
        Building building = new Building(x,y); // create a building
        Build build = new Build(building, x, y);
    }

    public Long getId() {
        return id;
    }

    public List<Worker> getWorkerList() {
        return workerList;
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
