package ch.uzh.ifi.seal.soprafs19.service;

import ch.uzh.ifi.seal.soprafs19.Application;
import ch.uzh.ifi.seal.soprafs19.constant.UserStatus;
import ch.uzh.ifi.seal.soprafs19.entity.Player;
import ch.uzh.ifi.seal.soprafs19.entity.User;
import ch.uzh.ifi.seal.soprafs19.entity.Worker;
import ch.uzh.ifi.seal.soprafs19.repository.ActionCommandRepository;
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

import java.util.List;
import java.util.Optional;

@WebAppConfiguration
@RunWith(SpringRunner.class)
@SpringBootTest(classes= Application.class)
public class PlayerServiceTest {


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

    @Autowired
    private ActionCommandRepository actionCommandRepository;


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
        testUser.setToken("b");
        testUser.setStatus(UserStatus.ONLINE);
        return testUser;
    }

    @Test
    @DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
    public void deletePlayerTest(){
        // set up player
        User user1 = this.userService.createUser(setupTestUser1());
        this.playerService.createPlayer(user1);
        Assert.assertTrue(this.playerRepository.findById(user1.getId()).isPresent());

        //delete Player
        this.playerService.deletePlayer(user1.getId());
        Assert.assertFalse(this.playerRepository.findById(user1.getId()).isPresent());
    }

}
