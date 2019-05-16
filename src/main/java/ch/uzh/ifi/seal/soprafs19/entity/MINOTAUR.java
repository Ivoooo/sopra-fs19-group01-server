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
import java.util.Optional;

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
    public Long getId(){
        return this.id;
    }
    @Override
    public String getName(){
        return this.name;
    }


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

        Player otherPlayer = null;

        for(Player player : game.getPlayers()){
            if (!player.getId().equals(this.getPlayer().getId())){
                otherPlayer = player;
            }
        }
        if(otherPlayer == null){
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "other Player could not be identified. [getPossibleMoves() Minotaur]");
        }


        if(allMoves2.contains(otherPlayer.getWorkerList().get(0).findPosition())){
            Coordinate possibleMoveOpp1 = otherPlayer.getGod().getPossibleMovesMinotaurOpponent(game,selectedWorker,otherPlayer.getWorkerList().get(0));
            if(possibleMoveOpp1 == null){
            allMoves2.remove(otherPlayer.getWorkerList().get(0).findPosition());
            }
        }
        if(allMoves2.contains(otherPlayer.getWorkerList().get(1).findPosition())){
            Coordinate possibleMoveOpp2 = otherPlayer.getGod().getPossibleMovesMinotaurOpponent(game,selectedWorker,otherPlayer.getWorkerList().get(1));
            if(possibleMoveOpp2 == null){
            allMoves2.remove(otherPlayer.getWorkerList().get(1).findPosition());
            }
        }


        // check athena condition
        this.checkAthenaCondition(game, this.getPlayer().getId(), selectedWorker, allMoves2);
        return allMoves2;
    }


}
