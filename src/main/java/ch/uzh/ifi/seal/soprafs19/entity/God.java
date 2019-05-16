package ch.uzh.ifi.seal.soprafs19.entity;
import com.fasterxml.jackson.annotation.JsonIgnore;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import javax.persistence.*;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

@Entity
public class God implements Serializable {

    String constBuild = "BUILD";
    String constMove = "MOVE";
    String constFinish = "FINISH";
    @Id
    @GeneratedValue
    private Long id;

    @Column
    private String name = "GOD";

    @OneToOne
    @JsonIgnore
    private Player player;

    public Long getId() {
        return id;
    }

    public String getName() {return name;}

    public List<Coordinate> getPossibleMoves(Game game, Worker selectedWorker){
        return getPossibleMovesBasic(game,selectedWorker);
    }

    public List<Coordinate> getPossibleBuilds(Game game, Worker selectedWorker){
        return getPossibleBuildsBasic(game,selectedWorker);
    }

    public Player getPlayer() {
        return player;
    }

    public void setPlayer(Player player) {
        this.player = player;
    }

    public List<Coordinate> getPossibleMovesBasic(Game game, Worker selectedWorker) {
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
        workerCoordinates.add(game.getPlayers().get(0).getWorkerList().get(0).findPosition());
        workerCoordinates.add(game.getPlayers().get(0).getWorkerList().get(1).findPosition());
        workerCoordinates.add(game.getPlayers().get(1).getWorkerList().get(0).findPosition());
        workerCoordinates.add(game.getPlayers().get(1).getWorkerList().get(1).findPosition());

        //remove all Coordinates where a worker is placed
        for(Coordinate coordinate : workerCoordinates){
            allMoves2.remove(coordinate);
        }
        // check athena condition
        this.checkAthenaCondition(game, this.getPlayer().getId(), selectedWorker, allMoves2);
        return allMoves2;
    }

    public List<Coordinate> getPossibleBuildsBasic(Game game, Worker selectedWorker) {
        Field field = game.getField();

        List<Coordinate> allMoves = selectedWorker.findNeighbouringSpaces();
        List<Coordinate> allMoves2 = new ArrayList<>();
        // remove all Neighbouring Buildings which are blocked
        for(Coordinate coordinate : allMoves){
            if(!field.getBuilding(coordinate.getX(), coordinate.getY()).isBlocked()){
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
            allMoves2.remove(coordinate);
        }
        return allMoves2;
    }

    public Game findLegalActionsAtBeginning(Game game){
        game.getLegalActions().removeAll(game.getLegalActions());
        game.addToLegalActions(constMove);
        return game;}

    public Game findLegalActionsAfterMove(Game game){
        game.getLegalActions().removeAll(game.getLegalActions());
        game.addToLegalActions(constBuild);
        return game;
    }

    public Game findLegalActionsAfterBuild(Game game){
        game.getLegalActions().removeAll(game.getLegalActions());
        game.addToLegalActions(constFinish);
        return game;
    }

    public Coordinate getPossibleMovesMinotaurOpponent(Game game, Worker minotaurWorker, Worker opponentWorker) {
        Field field = game.getField();

        Coordinate space2check = new Coordinate(opponentWorker.getX() + (opponentWorker.getX() - minotaurWorker.getX()), opponentWorker.getY() + (opponentWorker.getY() - minotaurWorker.getY()));
        if(space2check.getX() > 4 || space2check.getX() < 0 || space2check.getY() > 4 || space2check.getY() < 0){
            return null;
        }
        List<Coordinate> workerPositions = new ArrayList<>();
        
        Player player1 = game.getPlayers().get(0);
        Player player2 = game.getPlayers().get(1);

        workerPositions.add(player1.getWorkerList().get(0).findPosition());
        workerPositions.add(player1.getWorkerList().get(1).findPosition());
        workerPositions.add(player2.getWorkerList().get(0).findPosition());
        workerPositions.add(player2.getWorkerList().get(1).findPosition());

        if(!field.getBuilding(space2check.getX(),space2check.getY()).isBlocked() && !workerPositions.contains(space2check) &&field.getLevelOf(space2check.getX(),space2check.getY()) < 3){
            return space2check;
        }
        else {
        return null;
        }
    }

    public void checkAthenaCondition(Game game, Long godsPlayerId, Worker selectedWorker, List<Coordinate> allMoves2){
        List<ActionCommand> actionHistory = game.getActionHistory();
        //checking if other player's god is ATHENA and if one of his workers moved up in last move
        Player otherPlayer = null;
        for(Player player : game.getPlayers()){
            if (!player.getId().equals(godsPlayerId)){
                otherPlayer = player;
            }
        }

        if(otherPlayer == null){
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "other Player could not be identified. [checkAthenaCondition()]");
        }

        if(("ATHENA").equals(otherPlayer.getGod().getName())){
            //get the last Move action
            Move lastAthenaMove = null;
            int i = actionHistory.size()-1;
            for(int j=i;j>=0;j--){
                if(actionHistory.get(j).getPlayer().equals(otherPlayer)&& actionHistory.get(j).getClass().equals(Move.class)){
                    lastAthenaMove = (Move)actionHistory.get(j);
                    break;
                }
            }

            //check if the worker moved up
            if(lastAthenaMove != null){
                int originLevel = lastAthenaMove.getOriginLevel();
                int destinationLevel = lastAthenaMove.getDestinationLevel();

                //if opponent's worker moved up, currentPlayer's worker can't
                List<Coordinate> toRemove = new ArrayList<>();
                if(destinationLevel > originLevel) {
                    for (Coordinate coordinate : allMoves2) {
                        if(game.getField().getLevelOf(coordinate.getX(),coordinate.getY())>game.getField().getLevelOf(selectedWorker.findXPosition(),selectedWorker.findYPosition())){
                            toRemove.add(coordinate);
                        }
                    }
                    allMoves2.removeAll(toRemove);
                }
            }
        }
    }

}
