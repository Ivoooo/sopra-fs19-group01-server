package ch.uzh.ifi.seal.soprafs19.service;

import ch.uzh.ifi.seal.soprafs19.entity.ActionCommand;

public class ActionService {
    private ActionCommand commandToBeExecuted;

    //constructor, equivalent to "SetCommand()"
    public ActionService(ActionCommand command){
        commandToBeExecuted = command;
    }

    //getter
    public ActionCommand getCommandToBeExecuted() {
        return commandToBeExecuted;
    }

    public void executeSetCommand(){
        commandToBeExecuted.execute(); //equivalent to head first command pattern description "buttonWasPressed()"
    }
}
