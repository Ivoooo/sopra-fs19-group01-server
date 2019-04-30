package ch.uzh.ifi.seal.soprafs19.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import java.util.List;

@Entity
public class PROMETHEUS extends God{
    @Id
    @GeneratedValue
    @JsonIgnore
    private Long id;

    @Column
    private String name = "PROMETHEUS";

    public PROMETHEUS(Player player){
        this.setPlayer(player);
    }

    public PROMETHEUS(){}

    @Override
    public List<Coordinate> getPossibleMoves(Game game, Worker selectedWorker) {
        System.out.println("\n ######## PROMETHEUS getPossibleMoves HERE ######");
        List<Coordinate> allMoves2;
        Field field = game.getField();

        if( game.findLastCommand() instanceof Build && game.findLastCommand().getPlayer().equals(this.getPlayer())){
            System.out.println("\n ######## CASE 'Player did a Build before' ######\n");
            allMoves2 = this.getPossibleMovesBasic(game,selectedWorker);
            for (Coordinate coordinate : allMoves2){
                System.out.println("############ getPossibleMovesBasic X: " + coordinate.getX() + ", Y: " + coordinate.getY());
            }
            System.out.println("\n\n");
            List<Coordinate> allMoves1 = List.copyOf(allMoves2);

            //remove all which are upwards
            for (Coordinate coordinate : allMoves1){
                if(field.getLevelOf(coordinate.getX(),coordinate.getY()) > field.getLevelOf(selectedWorker.findXPosition(),selectedWorker.findYPosition())){
                    System.out.println("##### Coordinates to be removed because upwards. X: " + coordinate.getX() + ", Y: " + coordinate.getY());
                    allMoves2.remove(coordinate);
                }
            }

        }
        else {
            allMoves2 = this.getPossibleMovesBasic(game,selectedWorker);
        }
        //check athena condition
        this.checkAthenaCondition(game, this.getPlayer().getId(), selectedWorker ,allMoves2);
        return allMoves2;
    }

    @Override
    public Game findLegalActionsAtBeginning(Game game){
        game.getLegalActions().removeAll(game.getLegalActions());
        game.addToLegalActions("MOVE");
        game.addToLegalActions("BUILD");
        return game;}

    @Override
    public Game findLegalActionsAfterMove(Game game){
        game.getLegalActions().removeAll(game.getLegalActions());
        game.addToLegalActions("BUILD");
        return game;
    }
    @Override
    public Game findLegalActionsAfterBuild(Game game){
        game.getLegalActions().removeAll(game.getLegalActions());
        Build lastBuild = (Build) game.findLastCommand();

        if(game.getActionHistory().size() > 1){
            ActionCommand beforeLastCommand = game.getActionHistory().get(game.getActionHistory().size() - 2);
            if(lastBuild.getPlayer().equals(this.getPlayer()) && beforeLastCommand instanceof Move && beforeLastCommand.getPlayer().equals(this.getPlayer())){
                game.addToLegalActions("FINISH");
            }
            else {
                game.addToLegalActions("MOVE");
            }
        }
        else {
            game.addToLegalActions("MOVE");
        }

        return game;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }
}
