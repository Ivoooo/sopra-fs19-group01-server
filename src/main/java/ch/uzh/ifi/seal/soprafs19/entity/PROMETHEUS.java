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
        List<Coordinate> allMoves2;
        Field field = game.getField();

        if( game.findLastCommand() instanceof Build && game.findLastCommand().getPlayer().equals(this.getPlayer())){

            allMoves2 = this.getPossibleMovesBasic(game,selectedWorker);
            List<Coordinate> allMoves1 = allMoves2;

            //remove all which are upwards
            for (Coordinate coordinate : allMoves1){
                if(field.getLevelOf(coordinate.getX(),coordinate.getY()) > field.getLevelOf(selectedWorker.findXPosition(),selectedWorker.findYPosition())){
                    allMoves2.remove(coordinate);
                }
            }

        }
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
