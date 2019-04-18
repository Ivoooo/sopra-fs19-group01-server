package ch.uzh.ifi.seal.soprafs19.entity;

import ch.uzh.ifi.seal.soprafs19.constant.GameStatus;
import ch.uzh.ifi.seal.soprafs19.constant.GameType;
import com.fasterxml.jackson.annotation.JsonIgnore;
import org.hibernate.annotations.Fetch;
import org.hibernate.annotations.FetchMode;
import org.springframework.beans.factory.annotation.Autowired;

import javax.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
public class Game {
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue
    private long id;

    @Column
    private String ownerToken;

    @Column
    private GameType gameType;

    @Column
    private Long challengedUserId;

    @ElementCollection
    @Fetch(value = FetchMode.SUBSELECT)
    private List<Long> players;

    @Column
    private Player currentPlayer;

    @Column
    private Worker selectedWorker;

    @Column
    private GameStatus status;

    @OneToMany(mappedBy = "ofGame", fetch = FetchType.EAGER)
    @JsonIgnore
    private List<ActionCommand> actionHistory;

    @OneToOne(mappedBy = "game", cascade = CascadeType.REMOVE)
    private Field field;

    // constructor
    @Autowired
    public void playersListInit(){
        this.players.add(1L);
        this.players.clear();
    }

    // all getters
    public Long getId() {
        return id;
    }

    public Field getField() {
        return field;
    }

    public String getOwnerToken() {
        return ownerToken;
    }

    public List<Long> getPlayerIds() {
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

    public GameType getGameType() {
        return gameType;
    }

    public Long getChallengedUserId() {
        return challengedUserId;
    }


    public List<ActionCommand> getActionHistory() {
        return actionHistory;
    }

    /*public ActionCommand getLastCommand(){
        return this.actionHistory.get(this.actionHistory.size()-1);
    }*/


    // all setters
    public void setId(Long id) {
        this.id = id;
    }

    public void setGameType(GameType gameType) {
        this.gameType = gameType;
    }

    public void setChallengedUserId(Long challengedUserId) {
        this.challengedUserId = challengedUserId;
    }

    public void setOwner(String ownerToken) {
        this.ownerToken = ownerToken;
    }

    public void setPlayers(ArrayList<Long> playerIds) {
        this.players = playerIds;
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

    public void addToPlayers(Long playerId){
        this.players.add(playerId);
    }

    public void addToHistory(ActionCommand command){
        this.actionHistory.add(command);
    }

    public void setField(Field field) {
        this.field = field;
    }
}
