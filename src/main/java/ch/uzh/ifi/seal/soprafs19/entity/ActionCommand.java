package ch.uzh.ifi.seal.soprafs19.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;

import javax.persistence.*;
import java.io.Serializable;

@Entity
public class ActionCommand implements Serializable {
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue
    @JsonIgnore
    private Long id;

    @ManyToOne
    public Player player;

    @ManyToOne
    @JoinColumn(name = "GAME_ID")
    @JsonIgnore
    private Game ofGame;


    public Player getPlayer() {
        return player;
    }

    public void setPlayer(Player player) {
        this.player = player;
    }

    public Long getId() {
        return id;
    }

    public Game getOfGame() {
        return ofGame;
    }

    public void setOfGame(Game ofGame) {
        this.ofGame = ofGame;
    }
}
