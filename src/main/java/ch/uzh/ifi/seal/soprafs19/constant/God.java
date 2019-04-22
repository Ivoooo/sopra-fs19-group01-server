package ch.uzh.ifi.seal.soprafs19.constant;
import ch.uzh.ifi.seal.soprafs19.entity.Coordinate;
import ch.uzh.ifi.seal.soprafs19.entity.Game;
import ch.uzh.ifi.seal.soprafs19.entity.Player;
import ch.uzh.ifi.seal.soprafs19.entity.Worker;
import com.fasterxml.jackson.annotation.JsonIgnore;

import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.OneToOne;
import java.io.Serializable;
import java.util.List;

@Entity
public class God implements Serializable {

    @Id
    @GeneratedValue
    private Long id;

    @OneToOne
    @JsonIgnore
    private Player player;

    public List<Coordinate> getPossibleMoves(Game game, Worker worker){return null;}

    public List<Coordinate> getPossibleBuilds(Game game, Worker worker){return null;}

    public Player getPlayer() {
        return player;
    }

    public void setPlayer(Player player) {
        this.player = player;
    }
}
