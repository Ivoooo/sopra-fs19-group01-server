package ch.uzh.ifi.seal.soprafs19.entity;
import ch.uzh.ifi.seal.soprafs19.constant.God;
import javax.persistence.*;
import java.io.Serializable;
import java.util.List;

@Entity
public class Player implements Serializable {

    @Id
    private Long id;

    @Column
    private String token;

    @ManyToOne
    private Game game;

    @Column
    private God god;

    @Column
    public Worker selectedWorker;

    @OneToMany(mappedBy = "player")
    private List<Worker> workerList;

    public Player(String token){this.token = token;}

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
        Building building = new Building(); // create a building
        Build build = new Build(building, x, y);
    }

    public long getId() {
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
