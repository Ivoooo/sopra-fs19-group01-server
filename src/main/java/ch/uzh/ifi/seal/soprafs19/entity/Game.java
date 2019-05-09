package ch.uzh.ifi.seal.soprafs19.entity;
import ch.uzh.ifi.seal.soprafs19.constant.GameStatus;
import ch.uzh.ifi.seal.soprafs19.constant.GameType;
import org.hibernate.annotations.Fetch;
import org.hibernate.annotations.FetchMode;
import javax.persistence.*;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

@Entity
public class Game implements Serializable {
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
    private List<String> legalActions = new ArrayList<>();

    @ManyToMany(mappedBy = "games", fetch = FetchType.EAGER, cascade = CascadeType.REMOVE)
    @Fetch(FetchMode.SUBSELECT)
    private List<Player> players = new ArrayList<>();

    @Column
    private Long currentPlayer;

    @Column
    private GameStatus status;

   @ElementCollection
   private List<String> gods;

   
    @OneToMany(mappedBy = "ofGame", fetch = FetchType.EAGER, cascade = CascadeType.REMOVE)
    @Fetch(FetchMode.SUBSELECT)
    //@JsonIgnore
    private List<ActionCommand> actionHistory = new ArrayList<>();

    @OneToOne(mappedBy = "game", cascade = CascadeType.ALL)
    private Field field;

    // all getters
    public Long getId() {
        return id;
    }

    public List<String> getLegalActions() {
        return legalActions;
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

    public Long getCurrentPlayer() {
        return currentPlayer;
    }

    public List<String> getGods() {
        return gods;
    }

    public void setGods(List<String> gods) {
        this.gods = gods;
    }

    public GameStatus getStatus() {
        return status;
    }

    public Worker findWorkerByXY(int x, int y){
        List<Worker> workerList = new ArrayList<>();
        workerList.addAll(this.players.get(0).getWorkerList());
        workerList.addAll(this.players.get(1).getWorkerList());

        for(Worker worker : workerList){
            if(worker.getX() == x && worker.getY() == y){
                return worker;
            }
        }
        return  null;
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

    public ActionCommand findLastCommand(){
        if(this.actionHistory.size() > 0){return this.actionHistory.get(actionHistory.size()-1);}
        else {
            return null;
        }
    }


    // all setters
    public void setId(Long id) {
        this.id = id;
    }

    public void addToPlayers(Player player){
        this.players.add(player);
    }

    public void addToHistory(ActionCommand actionCommand){
        this.actionHistory.add(actionCommand);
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

    public void setCurrentPlayer(Long currentPlayerId) {
        this.currentPlayer = currentPlayerId;
    }


    public void setStatus(GameStatus status) {
        this.status = status;
    }

    public void setActionHistory(List<ActionCommand> actionHistory) {
        this.actionHistory = actionHistory;
    }

    public void addToLegalActions(String action){
        this.legalActions.add(action);
    }

    public void setLegalActions(List<String> legalActions) {
        this.legalActions = legalActions;
    }

    public void setField(Field field) {
        this.field = field;
    }
}
