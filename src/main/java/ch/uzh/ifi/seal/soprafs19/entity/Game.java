package ch.uzh.ifi.seal.soprafs19.entity;

import ch.uzh.ifi.seal.soprafs19.constant.GameStatus;
import ch.uzh.ifi.seal.soprafs19.constant.GameType;
import org.hibernate.annotations.Fetch;
import org.hibernate.annotations.FetchMode;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import javax.persistence.*;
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

    @OneToMany(mappedBy = "game", fetch = FetchType.EAGER)
    private List<Player> players;

    @Column
    private Player currentPlayer;

    @Column
    private Worker selectedWorker;

    @Column
    private GameStatus status;

    @OneToMany(mappedBy = "ofGame")
    private List<ActionCommand> actionHistory;

    @OneToOne
    private Field field;

    // constructor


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

    public GameType getGameType() {
        return gameType;
    }

    public Long getChallengedUserId() {
        return challengedUserId;
    }

    public Player getPlayerByToken(String token){
        if (this.players.get(0).getToken().equals(token)){return this.players.get(0);}
        if (this.players.get(1).getToken().equals(token)){return this.players.get(1);}
        else {throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Player with given token not found.");}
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



    public void addToPlayers(Player player){
        this.players.add(player);
    }

    public void addToHistory(ActionCommand command){
        this.actionHistory.add(command);
    }

    public void setField(Field field){
        this.field = field;
    }


}
