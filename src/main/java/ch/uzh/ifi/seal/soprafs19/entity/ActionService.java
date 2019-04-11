package ch.uzh.ifi.seal.soprafs19.entity;
import java.util.List;

public class ActionService {

    private ActionCommand commandToBeExecuted;
    private List<ActionCommand> possibleCommands;


    private void setCommandToBeExecuted(ActionCommand command){
        this.commandToBeExecuted = command;
    }

    public void setPossibleCommands(List<ActionCommand> possibleCommands) {
        this.possibleCommands = possibleCommands;
    }

    public ActionCommand getCommandToBeExecuted() {
        return commandToBeExecuted;
    }

    public List<ActionCommand> getPossibleCommands() {
        return possibleCommands;
    }
}
