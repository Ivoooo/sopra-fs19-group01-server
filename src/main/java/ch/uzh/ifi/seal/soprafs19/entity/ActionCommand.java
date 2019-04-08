package ch.uzh.ifi.seal.soprafs19.entity;

import java.io.Serializable;

public abstract class ActionCommand implements Serializable {
    public Player player;

    abstract public void execute();


}
