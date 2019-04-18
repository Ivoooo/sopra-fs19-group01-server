package ch.uzh.ifi.seal.soprafs19.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;

import javax.persistence.*;
import java.io.Serializable;

@Entity
public class ActionCommand implements Serializable {
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue
    private Long id;

    @Column
    @JsonIgnore
    public Player player;

    @ManyToOne
    @JoinColumn(name = "GAME_ID")
    private Game ofGame;

    public void execute(){};


}
