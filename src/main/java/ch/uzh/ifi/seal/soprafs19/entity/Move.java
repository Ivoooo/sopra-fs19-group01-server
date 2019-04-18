package ch.uzh.ifi.seal.soprafs19.entity;

public class Move extends ActionCommand{
    private int originX;
    private int originY;
    private int destinationX;
    private int destinationY;

    //constructor
    public Move(Player playedBy, int dx, int dy, int ox, int oy){
        this.destinationX = dx;
        this.destinationY = dy;
        this.originX = ox;
        this.originY = oy;
        this.player = playedBy;
    }

    public int getDestinationX() {
        return destinationX;
    }

    public int getDestinationY() {
        return destinationY;
    }

    public int getOriginX() {
        return originX;
    }

    public int getOriginY() {
        return originY;
    }

    public void setOriginX(int originX){
        this.originX = originX;
    }

    public void setOriginY(int originY){
        this.originY = originY;
    }

    public void setDestinationX(int destinationX) {
        this.destinationX = destinationX;
    }

    public void setDestinationY(int destinationY) {
        this.destinationY = destinationY;
    }

    public void execute(){
        this.player.selectedWorker.move(this.destinationX, this.destinationY);
    }
}
