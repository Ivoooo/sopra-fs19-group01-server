package ch.uzh.ifi.seal.soprafs19.entity;
import ch.uzh.ifi.seal.soprafs19.Application;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;


@RunWith(SpringRunner.class)
@SpringBootTest(classes= Application.class)
public class MoveTest {

    @Test
    public void moveTest(){
        Move move = new Move();
        move.setDestinationLevel(0);
        move.setOriginLevel(1);
        move.setOriginX(0);
        move.setOriginY(0);
        move.setDestinationX(1);
        move.setDestinationY(1);

        Assert.assertEquals(0,move.getDestinationLevel());
        Assert.assertEquals(1,move.getOriginLevel());
        Assert.assertEquals(1,move.getDestinationX());
        Assert.assertEquals(1,move.getDestinationY());
        Assert.assertEquals(0,move.getOriginX());
        Assert.assertEquals(0,move.getOriginY());
    }
}
