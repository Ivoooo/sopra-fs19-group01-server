package ch.uzh.ifi.seal.soprafs19.entity;

import ch.uzh.ifi.seal.soprafs19.constant.GameStatus;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import java.util.List;

@Entity
public class Game {
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue
    private Long id;

    @Column
    public String name;

    @Column
    private User owner;

    @Column
    private List<Player> players;

    @Column
    private Player currentPlayer;

    @Column
    private Worker selectedWorker;

    @Column
    private GameStatus status;

    private List<ActionCommand> actionHistory;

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


}
