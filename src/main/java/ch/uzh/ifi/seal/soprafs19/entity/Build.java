package ch.uzh.ifi.seal.soprafs19.entity;

public class Build extends ActionCommand {
    private int destinationX;
    private int destinationY;
    private Building building;

    // constructor
    public Build(Building buildin, int x, int y){
        destinationX = x;
        destinationY = y;
        building = buildin;
    }


    public void execute(){
        this.building.setBuilding(this.destinationX, this.destinationY);
    }

    //getters
    public int getDestinationX() {
        return destinationX;
    }

    public int getDestinationY() {
        return destinationY;
    }
}
