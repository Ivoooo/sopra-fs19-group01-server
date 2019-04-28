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
        System.out.println("#### MINOTAUR GET POSSIBLE MOVES ####");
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


        List<Coordinate> possibleMovesOpp1 = otherPlayer.getGod().getPossibleMovesMinotaurOpponent(game,otherPlayer.getWorkerList().get(0));
        System.out.println("### ID of W1: " + otherPlayer.getWorkerList().get(0).getId());

        for (Coordinate coordinate : possibleMovesOpp1){
            System.out.println("### Possible Opponent Moves W1. X: " + coordinate.getX() + ", Y: " + coordinate.getY());
        }

        List<Coordinate> possibleMovesOpp2 = otherPlayer.getGod().getPossibleMovesMinotaurOpponent(game,otherPlayer.getWorkerList().get(1));
        System.out.println("################ \n");
        System.out.println("### ID of W2: " + otherPlayer.getWorkerList().get(1).getId());
        for (Coordinate coordinate : possibleMovesOpp2){
            System.out.println("### Possible Opponent Moves W2. X: " + coordinate.getX() + ", Y: " + coordinate.getY());
        }

        if(possibleMovesOpp1.size() != 0){
            allMoves2.add(otherPlayer.getWorkerList().get(0).findPosition());
        }

        if(possibleMovesOpp2.size() != 0){
            allMoves2.add(otherPlayer.getWorkerList().get(1).findPosition());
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
