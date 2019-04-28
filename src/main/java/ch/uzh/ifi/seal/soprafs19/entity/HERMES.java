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


    /**
     * Only two possibilities: Hermes has not moved yet and therefore can move normally or Hermes has moved but only on
     * same level and therefore is still free to move horizontally
     */
    @Override
    public List<Coordinate> getPossibleMoves(Game game, Worker selectedWorker) {
        List<Coordinate> allMoves2 = new ArrayList<>();
        Field field = game.getField();


        //check if Hermes already moved once on same level
        if(game.findLastCommand() instanceof Move && game.findLastCommand().getPlayer().equals(this.getPlayer()) && ((Move) game.findLastCommand()).getDestinationLevel() == ((Move) game.findLastCommand()).getOriginLevel()){
            System.out.println("#### HERMES CASE 'HAS ALREADY MOVED ONCE'");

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
            System.out.println("#### HERMES CASE 'HAS NOT MOVED YET'");
            allMoves2 = this.getPossibleMovesBasic(game,selectedWorker);
        }
        return allMoves2;
    }

    @Override
    public Game findLegalActionsAtBeginning(Game game){
        game.getLegalActions().removeAll(game.getLegalActions());
        game.addToLegalActions("MOVE");
        return game;
    }
    @Override
    public Game findLegalActionsAfterMove(Game game){
        Move lastMove = (Move) game.findLastCommand();
        game.getLegalActions().removeAll(game.getLegalActions());

        if(lastMove.getOriginLevel() != lastMove.getDestinationLevel()){
            game.addToLegalActions("BUILD");
        }

        if(lastMove.getOriginLevel() == lastMove.getDestinationLevel()){
            game.addToLegalActions("MOVE");game.addToLegalActions("BUILD");
        }
        return game;
    }
    @Override
    public Game findLegalActionsAfterBuild(Game game){
        game.getLegalActions().removeAll(game.getLegalActions());

        game.addToLegalActions("FINISH");
        return game;
    }


    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }
}
