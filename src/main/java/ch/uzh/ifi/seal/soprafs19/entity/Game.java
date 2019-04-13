package ch.uzh.ifi.seal.soprafs19.entity;

import ch.uzh.ifi.seal.soprafs19.constant.GameStatus;

import javax.persistence.*;
import java.util.List;

@Entity
public class Game {
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue
    private Long id;

    @Column
    private String name;

    @Column
    private User owner;

    @OneToMany
    private List<Player> players;

    @OneToOne
    private Player currentPlayer;

    @Column
    private Worker selectedWorker;

    @Column
    private GameStatus status;

    @OneToMany
    private List<ActionCommand> actionHistory;

    // constructor
    public Game(String Name, User Owner, List<Player> Players, GameStatus Status){
        name = Name; owner = Owner; players = Players; status = Status;
    }


    // all getters
    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public User getOwner() {
        return owner;
    }

    public List<Player> getPlayers() {
        return players;
    }

    public Player getCurrentPlayer() {
        return currentPlayer;
    }

    public Worker getSelectedWorker() {
        return selectedWorker;
    }

    public GameStatus getStatus() {
        return status;
    }

    public ActionCommand getLastCommand(){
        return this.actionHistory.get(this.actionHistory.size()-1);
    }


    // all setters
    public void setId(Long id) {
        this.id = id;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setOwner(User owner) {
        this.owner = owner;
    }

    public void setPlayers(List<Player> players) {
        this.players = players;
    }

    public void setCurrentPlayer(Player currentPlayer) {
        this.currentPlayer = currentPlayer;
    }

    public void setSelectedWorker(Worker selectedWorker) {
        this.selectedWorker = selectedWorker;
    }

    public void setStatus(GameStatus status) {
        this.status = status;
    }

    public void addToHistory(ActionCommand command){
        this.actionHistory.add(command);
    }

    public void addToPlayers(Player player) {this.players.add(player);}
}
