package ch.uzh.ifi.seal.soprafs19.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;

import javax.persistence.*;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

@Entity
public class ActionCommand implements Serializable {
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue
    @JsonIgnore
    private Long id;

    @ManyToOne
    @JoinColumn(name="USER_ID")
    public Player player;

    @ManyToMany
    @JsonIgnore
    private List<Game> ofGame = new ArrayList<>();


    public Player getPlayer() {
        return player;
    }

    public void setPlayer(Player player) {
        this.player = player;
    }

    public Long getId() {
        return id;
    }

    public List<Game> getOfGame() {
        return ofGame;
    }

    public void addToGame(Game game){
        ofGame.add(game);
    }
    public void setOfGame(List<Game> ofGame) {
        this.ofGame = ofGame;
    }
}
