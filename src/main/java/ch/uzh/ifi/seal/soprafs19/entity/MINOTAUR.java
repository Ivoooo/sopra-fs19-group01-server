package ch.uzh.ifi.seal.soprafs19.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import java.util.ArrayList;
import java.util.List;

@Entity
public class MINOTAUR extends God {
    @Id
    @GeneratedValue
    @JsonIgnore
    private Long id;

    @Column
    private String name = "MINOTAUR";

    public MINOTAUR(Player player){
        this.setPlayer(player);
    }

    public MINOTAUR(){}

    @Override
    public List<Coordinate> getPossibleMoves(Game game, Worker selectedWorker) {
        Field field = game.getField();

        List<Coordinate> allMoves = selectedWorker.findNeighbouringSpaces();

        // remove all Neighbouring Buildings which are too high (more than + 1) or blocked
        List<Coordinate> allMoves2 = new ArrayList<>();
        for(Coordinate coordinate : allMoves){
            if(field.getLevelOf(coordinate.getX(), coordinate.getY())  <= 1+ field.getLevelOf(selectedWorker.findXPosition(),selectedWorker.findYPosition()) && !field.getBuilding(coordinate.getX(),coordinate.getY()).isBlocked()){
                allMoves2.add(coordinate);
            }
        }

        List<Coordinate> workerCoordinates = new ArrayList<>();
        workerCoordinates.add(this.getPlayer().getWorkerList().get(0).findPosition());
        workerCoordinates.add(this.getPlayer().getWorkerList().get(1).findPosition());

        Player otherPlayer = null;

        for(Player player : game.getPlayers()){
            if (!player.getId().equals(this.getPlayer().getId())){
                otherPlayer = player;
            }
        }
        if(otherPlayer == null){
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "other Player could not be identified. [getPossibleMoves() Minotaur]");
        }

        if(otherPlayer.getGod().getPossibleMovesMinotaurOpponent(game,otherPlayer.getWorkerList().get(0)).size() == 0){
            workerCoordinates.add(otherPlayer.getWorkerList().get(0).findPosition());
        }
        if(otherPlayer.getGod().getPossibleMovesMinotaurOpponent(game,otherPlayer.getWorkerList().get(1)).size() == 0){
            workerCoordinates.add(otherPlayer.getWorkerList().get(1).findPosition());
        }

        //remove all Coordinates where a worker is placed
        for(Coordinate coordinate : workerCoordinates){
            allMoves2.remove(coordinate);
        }


        return allMoves2;
    }


    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }
}
