package ch.uzh.ifi.seal.soprafs19.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import org.springframework.util.Assert;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import java.util.ArrayList;
import java.util.List;

@Entity
public class HERMES extends God {
    @Id
    @GeneratedValue
    @JsonIgnore
    private Long id;

    @Column
    private String name = "HERMES";

    public HERMES(Player player){
        this.setPlayer(player);
    }

    public HERMES(){}

    @Override
    public List<Coordinate> getPossibleMoves(Game game, Worker selectedWorker) {
        List<Coordinate> allMoves2 = new ArrayList<>();
        Field field = game.getField();

        //check if Hermes already moved once
        if(game.findLastCommand() instanceof Move && game.findLastCommand().getPlayer().equals(this.getPlayer()) && ((Move) game.findLastCommand()).getDestinationLevel() != ((Move) game.findLastCommand()).getOriginLevel()){
            Move lastMove = (Move) game.findLastCommand();
            //Assert.isTrue(lastMove.getOriginLevel()==lastMove.getDestinationLevel(),"Last move of Hermes was not level neutral, as it is expected!");

            // return neighbouring spaces on same level only!

            List<Coordinate> allMoves = selectedWorker.findNeighbouringSpaces();

            // remove all which are blocked or not on same level
            for(Coordinate coordinate : allMoves){
                if(field.getLevelOf(coordinate.getX(), coordinate.getY()).equals(field.getLevelOf(selectedWorker.findXPosition(), selectedWorker.findYPosition())) && !field.getBuilding(coordinate.getX(),coordinate.getY()).isBlocked()){
                    allMoves2.add(coordinate);
                }
            }

            List<Coordinate> workerCoordinates = new ArrayList<>();
            workerCoordinates.add(game.getPlayers().get(0).getWorkerList().get(0).findPosition());
            workerCoordinates.add(game.getPlayers().get(0).getWorkerList().get(1).findPosition());
            workerCoordinates.add(game.getPlayers().get(1).getWorkerList().get(0).findPosition());
            workerCoordinates.add(game.getPlayers().get(1).getWorkerList().get(1).findPosition());

            //remove all Coordinates where a worker is placed
            for(Coordinate coordinate : workerCoordinates){
                System.out.println(coordinate);
                allMoves2.remove(coordinate);
            }

        }

        //case Hermes has not moved yet
        else {
            allMoves2 = this.getPossibleMovesBasic(game,selectedWorker);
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
