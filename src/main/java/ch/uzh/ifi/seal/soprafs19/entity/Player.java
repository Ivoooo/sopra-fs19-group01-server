package ch.uzh.ifi.seal.soprafs19.entity;
import ch.uzh.ifi.seal.soprafs19.constant.God;
import com.fasterxml.jackson.annotation.JsonIgnore;
import org.hibernate.annotations.Fetch;
import org.hibernate.annotations.FetchMode;

import javax.persistence.*;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;


@Entity
public class Player implements Serializable {

    @Id
    private Long id;

    @Column
    private String token;

    @ManyToMany(fetch = FetchType.EAGER)
    @JsonIgnore
    private List<Game> games = new ArrayList<>();

    @OneToOne(mappedBy = "player", cascade = CascadeType.REMOVE)
    @JsonIgnore
    private God god;

    @OneToMany(mappedBy = "player", cascade = CascadeType.REMOVE)
    private List<ActionCommand> commandHistory;


    /*@OneToOne(mappedBy = "players")
    public Worker selectedWorker;*/

    @ManyToMany(mappedBy = "players", fetch = FetchType.EAGER, cascade = CascadeType.REMOVE)
    @Fetch(value = FetchMode.SELECT)
    private List<Worker> workerList = new ArrayList<>();

    //default constructor
    public Player(){}

    //public Player(String token){this.token = token;}

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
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

    /*public Worker getSelectedWorker() {
        return selectedWorker;
    }*/

    public void setId(long id) {
        this.id = id;
    }

    public void setGod(God god) {
        this.god = god;
    }

    /*public void setSelectedWorker(Worker selectedWorker) {
        this.selectedWorker = selectedWorker;
    }*/

    public void setGames(List<Game> games) {
        this.games = games;
    }

    public void addToGames(Game game){
        this.games.add(game);
    }

    public void addToWorkerList(Worker worker){
        this.workerList.add(worker);
    }

    public List<Game> getGames() {
        return games;
    }

    public void setWorkerList(List<Worker> workerList) {
        this.workerList = workerList;
    }
}
