package ch.uzh.ifi.seal.soprafs19.entity;

public class Move extends ActionCommand{
    private int destinationX;
    private int destinationY;

    //constructor
    public Move(Player playedBy, int x, int y){
        destinationX = x; destinationY = y; player = playedBy;
    }

    public int getDestinationX() {
        return destinationX;
    }

    public int getDestinationY() {
        return destinationY;
    }

    public void execute(){
        this.player.selectedWorker.move(this.destinationX, this.destinationY);
    }
}
