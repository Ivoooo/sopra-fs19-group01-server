package ch.uzh.ifi.seal.soprafs19.service;

import ch.uzh.ifi.seal.soprafs19.Application;
import ch.uzh.ifi.seal.soprafs19.constant.GameStatus;
import ch.uzh.ifi.seal.soprafs19.constant.UserStatus;
import ch.uzh.ifi.seal.soprafs19.entity.Game;
import ch.uzh.ifi.seal.soprafs19.entity.User;
import ch.uzh.ifi.seal.soprafs19.repository.GameRepository;
import ch.uzh.ifi.seal.soprafs19.repository.UserRepository;
import ch.uzh.ifi.seal.soprafs19.service.UserService;
import net.bytebuddy.build.Plugin;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Ignore;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.junit4.SpringRunner;
import org.springframework.test.context.web.WebAppConfiguration;
import org.springframework.web.server.ResponseStatusException;

import java.text.DateFormat;
import java.util.Date;
import java.util.Optional;

/**
 * Test class for the UserResource REST resource.
 *
 * @see UserService
 */

@WebAppConfiguration
@RunWith(SpringRunner.class)
@SpringBootTest(classes= Application.class)
public class UserServiceTest {


    @Qualifier("userRepository")
    @Autowired
    private UserRepository userRepository;

    @Autowired
    private UserService userService;

    @Autowired
    private GameRepository gameRepository;

    @Autowired
    private GameService gameService;

    @Autowired
    private PlayerService playerService;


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
    public void createUserTest() {
        //System.out.println(userRepository.findByUsername("testUsername"));
        Assert.assertEquals(Optional.empty(), userRepository.findByUsername("testUsername"));
        User testUser = setupTestUser1();
        try {
            User createdUser = userService.createUser(testUser);
            Assert.assertNotNull(createdUser.getToken());
            Assert.assertNotNull(createdUser.getId());
            Assert.assertEquals(createdUser.getStatus(), UserStatus.ONLINE);
            Assert.assertEquals(createdUser, userRepository.findByToken(createdUser.getToken()).get());

        }
        catch (ResponseStatusException exception){
            throw new ResponseStatusException(exception.getStatus(),exception.getMessage(), exception);
        }
    }

    @Test
    @DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
    public void updateUserTest(){
        User testUser = setupTestUser1();

        User updateUser = new User();
        updateUser.setName("newName");
        updateUser.setPassword("newPw");
        updateUser.setUsername("newUsername");
        updateUser.setToken("g");
        updateUser.setStatus(UserStatus.OFFLINE);
        try {

            Assert.assertEquals(updateUser.getName(), userService.updateUser(testUser,updateUser).getName());
            Assert.assertEquals(updateUser.getUsername(), userService.updateUser(testUser,updateUser).getUsername());
            Assert.assertEquals(updateUser.getPassword(), userService.updateUser(testUser,updateUser).getPassword());
            Assert.assertEquals(updateUser.getStatus(), userService.updateUser(testUser,updateUser).getStatus());

        }
        catch (ResponseStatusException exception){
            throw new ResponseStatusException(exception.getStatus(), exception.getMessage(), exception);
        }
    }

    @Test
    @DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
    public void freeUserTest(){
        User user1 = this.userService.createUser(setupTestUser1());
        User user2 = this.userService.createUser(setupTestUser2());

        // create a game
        Game game = this.gameService.createGame(user1.getToken(), GameStatus.PENDING);
        game.setChallengedUserId(user2.getId());
        //Assert.assertTrue(gameRepository.findById(game.getId()).get().getActionHistory().isEmpty());

        this.userService.freeUserFromGame(user2);
        Assert.assertNull(user2.getChallengedInGame());
    }

    @Test
    @DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
    public void increaseUserScoreByPlayerIdTest(){
        User user = this.userService.createUser(setupTestUser1());
        Assert.assertEquals(0,user.getScore());

        //player has same id as user
        this.userService.increaseUserScoreByPlayerId(user.getId());
        Assert.assertEquals(1,this.userRepository.findById(user.getId()).get().getScore());
    }
}
