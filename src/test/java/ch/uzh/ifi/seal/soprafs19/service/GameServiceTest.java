package ch.uzh.ifi.seal.soprafs19.service;

import ch.uzh.ifi.seal.soprafs19.Application;
import ch.uzh.ifi.seal.soprafs19.constant.GameStatus;
import ch.uzh.ifi.seal.soprafs19.constant.UserStatus;
import ch.uzh.ifi.seal.soprafs19.entity.Building;
import ch.uzh.ifi.seal.soprafs19.entity.Game;
import ch.uzh.ifi.seal.soprafs19.entity.User;
import ch.uzh.ifi.seal.soprafs19.repository.GameRepository;
import ch.uzh.ifi.seal.soprafs19.repository.PlayerRepository;
import ch.uzh.ifi.seal.soprafs19.repository.UserRepository;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.junit4.SpringRunner;
import org.springframework.test.context.web.WebAppConfiguration;


@WebAppConfiguration
@RunWith(SpringRunner.class)
@SpringBootTest(classes= Application.class)
public class GameServiceTest {


    @Qualifier("userRepository")
    @Autowired
    private UserRepository userRepository;

    @Autowired
    private UserService userService;

    @Autowired
    private GameService gameService;

    @Autowired
    private GameRepository gameRepository;

    @Autowired
    private PlayerService playerService;

   @Autowired
   private PlayerRepository playerRepository;


    public User setupTestUser1(){
        User testUser = new User();
        testUser.setName("testName");
        testUser.setUsername("testUsername");
        testUser.setPassword("testPassword");
        testUser.setToken("g");
        testUser.setStatus(UserStatus.ONLINE);
        return testUser;
    }
    public User setupTestUser2(){
        User testUser = new User();
        testUser.setName("testName2");
        testUser.setUsername("testUsername2");
        testUser.setPassword("testPassword");
        testUser.setToken("g");
        testUser.setStatus(UserStatus.ONLINE);
        return testUser;
    }

    @Test
    @DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
    public void createFieldTest(){
        User user1 = this.userService.createUser(setupTestUser1());
        User user2 = this.userService.createUser(setupTestUser2());

        //created a game
        Game newGame = this.gameService.createGame(user1.getToken(), GameStatus.PENDING);
        newGame.setChallengedUserId(user2.getId());
        user2.setChallengedInGame(newGame.getId());

        /*
        //started the game
        this.playerService.createPlayer(user1);
        this.gameService.addPlayerToGame(newGame.getId(), user1.getId());
        this.playerService.initiateWorkers(user1.getId());

        // create and add opponent Player
        this.playerService.createPlayer(user2);
        this.gameService.addPlayerToGame(newGame.getId(),user2.getId());
        this.playerService.initiateWorkers(user2.getId());*/

        // create field
        this.gameService.createField(newGame);

        //game has started
        newGame.setStatus(GameStatus.RUNNING);
        this.gameRepository.save(newGame);

        Assert.assertNotEquals(newGame.getField(), null);
        Assert.assertTrue(newGame.getField().getBuilding(0,0) instanceof Building);
    }
}

