package ch.uzh.ifi.seal.soprafs19.entity;

import javax.persistence.*;
import java.io.Serializable;

@Entity
public abstract class ActionCommand implements Serializable {
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue
    private Long id;

    @Column
    public Player player;

    @ManyToOne(fetch = FetchType.EAGER)
    private Game ofGame;

    abstract public void execute();


}
