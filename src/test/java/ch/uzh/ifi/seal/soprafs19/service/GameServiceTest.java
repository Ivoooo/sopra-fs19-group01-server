package ch.uzh.ifi.seal.soprafs19.service;

import ch.uzh.ifi.seal.soprafs19.Application;
import ch.uzh.ifi.seal.soprafs19.constant.GameStatus;
import ch.uzh.ifi.seal.soprafs19.constant.UserStatus;
import ch.uzh.ifi.seal.soprafs19.entity.User;
import ch.uzh.ifi.seal.soprafs19.entity.Game;
import ch.uzh.ifi.seal.soprafs19.repository.UserRepository;
import ch.uzh.ifi.seal.soprafs19.repository.GameRepository;
import ch.uzh.ifi.seal.soprafs19.service.UserService;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.junit4.SpringRunner;
import org.springframework.test.context.web.WebAppConfiguration;
import org.springframework.web.server.ResponseStatusException;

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
public class GameServiceTest {

    @Qualifier("userRepository")
    @Autowired
    private UserRepository userRepository;

    @Qualifier("gameRepository")
    @Autowired
    private GameRepository gameRepository;

    @Autowired
    private UserService userService;

    @Autowired
    private GameService gameService;

    public User setupTestUser(){
        User testUser = new User();
        testUser.setName("testName");
        testUser.setUsername("testUsername");
        testUser.setPassword("testPassword");
        return testUser;
    }

    public User setupTestUser2(){
        User testUser = new User();
        testUser.setName("testName2");
        testUser.setUsername("testUsername2");
        testUser.setPassword("testPassword");
        return testUser;
    }

    @Test
    @DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
    public void createGameTest(){
        User player1 = setupTestUser();
        User player2 = setupTestUser2();
        GameStatus status = GameStatus.PENDING;


        Game newGame = this.gameService.createGame(player1.getToken(),status);

        try{
            Assert.assertFalse(this.gameRepository.findById(newGame.getId()).isEmpty());
            Assert.assertEquals(newGame.getId(), this.gameRepository.findById(newGame.getId()).get().getId());
            Assert.assertEquals(player1.getToken(), this.gameRepository.findById(newGame.getId()).get().getOwnerToken());
            Assert.assertEquals(GameStatus.PENDING, this.gameRepository.findById(newGame.getId()).get().getStatus());
        }
        catch (ResponseStatusException exception){
            throw new ResponseStatusException(exception.getStatus(),exception.getMessage(), exception);
        }
    }

    /*@Test //TODO: how to test authenticate?
    @DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
    public void authenticateTest(){
        User player1 = this.userService.createUser(setupTestUser());
        User player2 = this.userService.createUser(setupTestUser2());

        Long idPlayer1 = player1.getId();
        String tokenPlayer1 = player1.getToken();

        Long idPlayer2 = player2.getId();
        String tokenPlayer2 = player2.getToken();
    }*/


    @Test
    @DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
    public void createFieldTest(){
        User player1 = setupTestUser();
        User player2 = setupTestUser2();
        GameStatus status = GameStatus.PENDING;


        Game newGame = this.gameService.createGame(player1.getToken(),status);

        Assert.assertFalse(this.gameRepository.findById(newGame.getId()).isEmpty());
        Assert.assertEquals(newGame.getField(), null);

        newGame.setField(this.gameService.createField(newGame.getId()));
        Assert.assertNotEquals(newGame.getField(), null);
    }

    @Test
    @DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
    public void deleteGameTest(){
        //create game and users
        User player1 = this.userService.createUser(setupTestUser());
        User player2 = this.userService.createUser(setupTestUser2());
        GameStatus status = GameStatus.PENDING;


        Game newGame = this.gameService.createGame(player1.getToken(),status);

        try{
            Assert.assertFalse(this.gameRepository.findById(newGame.getId()).isEmpty());
            Assert.assertEquals(newGame.getId(), this.gameRepository.findById(newGame.getId()).get().getId());
            Assert.assertEquals(player1.getToken(), this.gameRepository.findById(newGame.getId()).get().getOwnerToken());
            Assert.assertEquals(GameStatus.PENDING, this.gameRepository.findById(newGame.getId()).get().getStatus());
        }
        catch (ResponseStatusException exception){
            throw new ResponseStatusException(exception.getStatus(),exception.getMessage(), exception);
        }

        // delete game
        this.gameService.deleteGame(newGame.getId(), player1.getToken());
        try{
            Assert.assertEquals(GameStatus.DELETED, this.gameRepository.findById(newGame.getId()).get().getStatus());
        }
        catch (ResponseStatusException exception){
            throw new ResponseStatusException(exception.getStatus(),exception.getMessage(), exception);
        }
    }



}
