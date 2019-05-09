package ch.uzh.ifi.seal.soprafs19.service;

import ch.uzh.ifi.seal.soprafs19.Application;
import ch.uzh.ifi.seal.soprafs19.constant.GameStatus;
import ch.uzh.ifi.seal.soprafs19.constant.UserStatus;
import ch.uzh.ifi.seal.soprafs19.entity.*;
import ch.uzh.ifi.seal.soprafs19.repository.ActionCommandRepository;
import ch.uzh.ifi.seal.soprafs19.repository.GameRepository;
import ch.uzh.ifi.seal.soprafs19.repository.PlayerRepository;
import ch.uzh.ifi.seal.soprafs19.repository.UserRepository;
import org.junit.Assert;
import org.junit.Ignore;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.junit4.SpringRunner;
import org.springframework.test.context.web.WebAppConfiguration;

import javax.validation.constraints.AssertFalse;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;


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
    public void createGameTest(){
        User user1 = this.userService.createUser(setupTestUser1());

        // create a game
        Game game = this.gameService.createGame(user1.getToken(), GameStatus.PENDING);
        Long gameId = game.getId();
        Assert.assertEquals(game.getOwnerToken(), user1.getToken());
        Assert.assertEquals(game.getStatus(),GameStatus.PENDING);
        Assert.assertTrue(gameRepository.findById(gameId).isPresent());
        Assert.assertEquals(game.getId(), gameRepository.findById(gameId).get().getId());
    }

    @Test
    @DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
    public void deleteGameChallengeTest(){
        User user1 = this.userService.createUser(setupTestUser1());

        // create a game
        Game game = this.gameService.createGame(user1.getToken(), GameStatus.PENDING);
        Assert.assertEquals(game.getOwnerToken(), user1.getToken());
        Assert.assertEquals(game.getStatus(), GameStatus.PENDING);

        Long gameId = game.getId();
        this.gameService.deleteGameChallenge(gameId);
        Assert.assertEquals(gameRepository.findById(gameId).get().getStatus(), GameStatus.DELETED);
    }

    @Test
    @DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
    public void addPlayerToGameTest(){
        User user1 = this.userService.createUser(setupTestUser1());
        User user2 = this.userService.createUser(setupTestUser2());

        // create a game
        Game game = this.gameService.createGame(user1.getToken(), GameStatus.PENDING);
        game.setChallengedUserId(user2.getId());
        Assert.assertTrue(gameRepository.findById(game.getId()).get().getPlayers().isEmpty());

        //Players need to be set to be able to test this method
        this.playerService.createPlayer(user1);
        this.playerService.createPlayer(user2);
        this.gameService.addPlayerToGame(game.getId(), user1.getId());
        this.gameService.addPlayerToGame(game.getId(), user2.getId());
        Assert.assertTrue(this.playerRepository.findById(user1.getId()).isPresent());
        Assert.assertTrue(this.playerRepository.findById(user2.getId()).isPresent());


        Assert.assertEquals(gameRepository.findById(game.getId()).get().getPlayers().size(), 2);
        Assert.assertEquals(gameRepository.findById(game.getId()).get().getPlayers().get(0).getId(), user1.getId());
        Assert.assertEquals(gameRepository.findById(game.getId()).get().getPlayers().get(1).getId(), user2.getId());
    }

    @Test
    @DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
    public void abandonGame(){
        User user1 = this.userService.createUser(setupTestUser1());
        User user2 = this.userService.createUser(setupTestUser2());

        // create a game
        Game game = this.gameService.createGame(user1.getToken(), GameStatus.PENDING);
        game.setChallengedUserId(user2.getId());
        Assert.assertEquals(game.getStatus(), GameStatus.PENDING);

        //Players need to be set to be able to test this method
        this.playerService.createPlayer(user1);
        this.playerService.createPlayer(user2);
        this.gameService.addPlayerToGame(game.getId(), user1.getId());
        this.gameService.addPlayerToGame(game.getId(), user2.getId());


        this.gameService.abandonGame(game.getId());
        Assert.assertEquals(gameRepository.findById(game.getId()).get().getStatus(), GameStatus.DELETED);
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

        // create field
        this.gameService.createField(newGame);

        //game has started
        newGame.setStatus(GameStatus.RUNNING);
        this.gameRepository.save(newGame);

        Assert.assertNotEquals(newGame.getField(), null);
        Assert.assertTrue(newGame.getField().getBuilding(0,0) instanceof Building);
    }

    @Test
    @DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
    public void levelUp(){
        User user1 = this.userService.createUser(setupTestUser1());
        User user2 = this.userService.createUser(setupTestUser2());

        //created a game
        Game newGame = this.gameService.createGame(user1.getToken(), GameStatus.PENDING);
        newGame.setChallengedUserId(user2.getId());
        user2.setChallengedInGame(newGame.getId());

        // create field
        this.gameService.createField(newGame);

        newGame.getField().getBuilding(1,1).setLevel(2);
        newGame.getField().getBuilding(1,1).levelUp();
        Assert.assertFalse(newGame.getField().getBuilding(1, 1).isBlocked());
        Assert.assertEquals(newGame.getField().getBuilding(1,1).getLevel(), 3);

        newGame.getField().getBuilding(1,1).levelUp();
        Assert.assertTrue(newGame.getField().getBuilding(1,1).isBlocked());

    }

    @Test
    @DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
    public void createBuildObjectTest(){
        User user1 = this.userService.createUser(setupTestUser1());
        User user2 = this.userService.createUser(setupTestUser2());

        // create a game
        Game game = this.gameService.createGame(user1.getToken(), GameStatus.PENDING);
        game.setChallengedUserId(user2.getId());

        //Players need to be set to be able to test this method
        this.playerService.createPlayer(user1);
        this.playerService.createPlayer(user2);
        this.gameService.addPlayerToGame(game.getId(), user1.getId());
        this.gameService.addPlayerToGame(game.getId(), user2.getId());

        Long buildId =this.gameService.createBuildObject(gameRepository.findById(game.getId()).get().getPlayers().get(0).getId(), 0,0);
        Assert.assertEquals(buildId, this.actionCommandRepository.findById(buildId).get().getId());
        Assert.assertEquals(this.gameRepository.findById(game.getId()).get().getPlayers().get(0).getId(), this.actionCommandRepository.findById(buildId).get().getPlayer().getId());
    }

    @Test
    @DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
    public void createMoveObjectTest(){
        User user1 = this.userService.createUser(setupTestUser1());
        User user2 = this.userService.createUser(setupTestUser2());

        // create a game
        Game game = this.gameService.createGame(user1.getToken(), GameStatus.PENDING);
        game.setChallengedUserId(user2.getId());
        Assert.assertTrue(gameRepository.findById(game.getId()).get().getActionHistory().isEmpty());

        //Players need to be set to be able to test this method
        this.playerService.createPlayer(user1);
        this.playerService.createPlayer(user2);
        this.gameService.addPlayerToGame(game.getId(), user1.getId());
        this.gameService.addPlayerToGame(game.getId(), user2.getId());

        Long moveId =this.gameService.createMoveObject(gameRepository.findById(game.getId()).get().getPlayers().get(0).getId(), 0,0, 1,1,0,1);
        Move move= (Move)this.actionCommandRepository.findById(moveId).get();
        Assert.assertEquals(moveId, this.actionCommandRepository.findById(moveId).get().getId());
        Assert.assertEquals(this.gameRepository.findById(game.getId()).get().getPlayers().get(0).getId(), this.actionCommandRepository.findById(moveId).get().getPlayer().getId());
        Assert.assertEquals(1,move.getDestinationX());
        Assert.assertEquals(1,move.getDestinationY());
        Assert.assertEquals(1,move.getDestinationLevel());
        Assert.assertEquals(0,move.getOriginX());
        Assert.assertEquals(0,move.getOriginY());
        Assert.assertEquals(0,move.getOriginLevel());
    }

    @Test
    @DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
    public void addCommandToHistoryTest(){
        User user1 = this.userService.createUser(setupTestUser1());
        User user2 = this.userService.createUser(setupTestUser2());

        // create a game
        Game game = this.gameService.createGame(user1.getToken(), GameStatus.PENDING);
        game.setChallengedUserId(user2.getId());
        Assert.assertTrue(gameRepository.findById(game.getId()).get().getActionHistory().isEmpty());

        //Players need to be set to be able to test this method
        this.playerService.createPlayer(user1);
        this.playerService.createPlayer(user2);
        this.gameService.addPlayerToGame(game.getId(), user1.getId());
        this.gameService.addPlayerToGame(game.getId(), user2.getId());

        //create move and build object
        Long moveId =this.gameService.createMoveObject(gameRepository.findById(game.getId()).get().getPlayers().get(0).getId(), 0,0, 1,1,0,1);
        Move move= (Move)this.actionCommandRepository.findById(moveId).get();
        Long buildId =this.gameService.createBuildObject(gameRepository.findById(game.getId()).get().getPlayers().get(0).getId(), 0,0);
        Build build = (Build) this.actionCommandRepository.findById(buildId).get();

        //add object to ActionHistory
        this.gameService.addCommandToHistory(move.getId(), this.gameRepository.findById(game.getId()).get().getId());
        this.gameService.addCommandToHistory(build.getId(), this.gameRepository.findById(game.getId()).get().getId());

        Assert.assertEquals(2,this.gameRepository.findById(game.getId()).get().getActionHistory().size());
        Assert.assertEquals(this.gameRepository.findById(game.getId()).get().getActionHistory().get(0).getClass(), Move.class);
        Assert.assertEquals(this.gameRepository.findById(game.getId()).get().getActionHistory().get(1).getClass(), Build.class);
    }

}

