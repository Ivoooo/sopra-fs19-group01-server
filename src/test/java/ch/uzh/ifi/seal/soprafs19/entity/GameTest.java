package ch.uzh.ifi.seal.soprafs19.entity;
import ch.uzh.ifi.seal.soprafs19.Application;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;

import java.util.ArrayList;
import java.util.List;

@RunWith(SpringRunner.class)
@SpringBootTest(classes= Application.class)
public class GameTest {

    @Test
    public void gameTest(){
        Game game = new Game();
        game.setId((long)5);
        List<Player> players = new ArrayList<>();
        game.setPlayers(players);
        List<ActionCommand> actionHistory = new ArrayList<>();
        game.setActionHistory(actionHistory);
        List<String> legalActions = new ArrayList<>();
        legalActions.add("TEST");
        game.setLegalActions(legalActions);

        Assert.assertEquals((long) game.getId(), (long) 5);
        Assert.assertEquals(game.getPlayers(), players);
        Assert.assertEquals(game.getActionHistory(),actionHistory);
        Assert.assertEquals(game.getLegalActions().get(0),"TEST");
    }
}
