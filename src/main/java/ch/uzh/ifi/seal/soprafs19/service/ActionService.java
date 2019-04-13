package ch.uzh.ifi.seal.soprafs19.service;

import ch.uzh.ifi.seal.soprafs19.entity.ActionCommand;
import org.springframework.stereotype.Service;
import javax.transaction.Transactional;


@Transactional
@Service
public class ActionService {

    private ActionCommand commandToBeExecuted;

    public ActionCommand getCommandToBeExecuted() {
        return commandToBeExecuted;
    }

    public void executeSetCommand(){
        commandToBeExecuted.execute(); //equivalent to head first command pattern description "buttonWasPressed()"
    }
}
