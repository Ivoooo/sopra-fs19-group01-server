package ch.uzh.ifi.seal.soprafs19.service;

import ch.uzh.ifi.seal.soprafs19.Application;
import ch.uzh.ifi.seal.soprafs19.constant.GameStatus;
import ch.uzh.ifi.seal.soprafs19.constant.UserStatus;
import ch.uzh.ifi.seal.soprafs19.entity.*;
import ch.uzh.ifi.seal.soprafs19.repository.*;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.junit4.SpringRunner;
import org.springframework.test.context.web.WebAppConfiguration;

import java.time.LocalDateTime;
import java.util.*;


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

    @Autowired
    private WorkerRepository workerRepository;



    public User setupTestUser(){
        User testUser = new User();
        testUser.setName("testName");
        testUser.setUsername("testUsername");
        testUser.setPassword("testPassword");
        testUser.setToken("g");
        testUser.setStatus(UserStatus.ONLINE);
        return testUser;
    }

    public Map<String, String> setUpTwoUsers(){
        User user1 = new User();
        user1.setUsername("testUser");
        user1.setPassword("testPassword");
        user1.setToken(UUID.randomUUID().toString());
        user1.setStatus(UserStatus.ONLINE);
        user1.setCreationDate(LocalDateTime.now());
        userRepository.save(user1);
        User user2 = new User();
        user2.setUsername("testUser2");
        user2.setPassword("testPassword2");
        user2.setToken(UUID.randomUUID().toString());
        user2.setStatus(UserStatus.ONLINE);
        user2.setCreationDate(LocalDateTime.now());
        userRepository.save(user2);

        Map<String, String> map = new HashMap<String, String>();
        map.put("opponentToken", user2.getToken());
        map.put("ownerToken", user1.getToken());
        return map;
    }

    public Game createGameAndSetPlayers(String ownerToken, String opponentToken){
        Optional<User> user1 = this.userService.getUserByToken(ownerToken);
        Optional<User> user2 = this.userService.getUserByToken(opponentToken);

        Game newGame = this.gameService.createGame(user1.get().getToken(), GameStatus.PENDING);
        newGame.setChallengedUserId(user2.get().getId());
        user2.get().setChallengedInGame(newGame.getId());

        // create field
        this.gameService.createField(newGame);

        // set players
        this.playerService.createPlayer(user1.get());
        this.playerService.createPlayer(user2.get());
        this.gameService.addPlayerToGame(newGame.getId(), user1.get().getId());
        this.gameService.addPlayerToGame(newGame.getId(), user2.get().getId());
        return newGame;
    }

    public Game createGame(String ownerToken, String opponentToken){
        Optional<User> user1 = this.userService.getUserByToken(ownerToken);
        Optional<User> user2 = this.userService.getUserByToken(opponentToken);

        Game newGame = this.gameService.createGame(user1.get().getToken(), GameStatus.PENDING);
        newGame.setChallengedUserId(user2.get().getId());
        user2.get().setChallengedInGame(newGame.getId());
        return newGame;
    }

    @Test
    @DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
    public void createGameTest(){
        User user1 = this.userService.createUser(setupTestUser());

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
        //set up two users
        Map<String,String> map = this.setUpTwoUsers();

        //created a game
        Game game = this.createGame(map.get("ownerToken"),map.get("opponentToken"));
        Assert.assertEquals(game.getStatus(), GameStatus.PENDING);

        Long gameId = game.getId();
        this.gameService.deleteGameChallenge(gameId);
        Assert.assertEquals(gameRepository.findById(gameId).get().getStatus(), GameStatus.DELETED);
    }

    @Test
    @DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
    public void addPlayerToGameTest(){
        //set up two users
        Map<String,String> map = this.setUpTwoUsers();

        //created a game
        Game game = this.createGame(map.get("ownerToken"),map.get("opponentToken"));
        Assert.assertTrue(gameRepository.findById(game.getId()).get().getPlayers().isEmpty());

        //set players
        User user1=this.userRepository.findByToken(map.get("ownerToken")).get();
        User user2=this.userRepository.findByToken(map.get("opponentToken")).get();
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
        //set up two users
        Map<String,String> map = this.setUpTwoUsers();

        //created a game & set players
        Game game = this.createGameAndSetPlayers(map.get("ownerToken"),map.get("opponentToken"));

        this.gameService.abandonGame(game.getId());
        Assert.assertEquals(gameRepository.findById(game.getId()).get().getStatus(), GameStatus.DELETED);
    }

    @Test
    @DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
    public void createFieldTest(){
        //set up two users
        Map<String,String> map = this.setUpTwoUsers();

        //created a game
        Game newGame = this.createGame(map.get("ownerToken"),map.get("opponentToken"));

        // create field
        this.gameService.createField(newGame);

        Assert.assertNotEquals(newGame.getField(), null);
        Assert.assertTrue(newGame.getField().getBuilding(0,0) instanceof Building);
    }

    @Test
    @DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
    public void replaceFieldTest(){
        //set up two users
        Map<String,String> map = this.setUpTwoUsers();

        //created a game & set players
        Game game = this.createGameAndSetPlayers(map.get("ownerToken"),map.get("opponentToken"));
        Player player1 = this.playerRepository.findById(this.userService.getUserByToken(map.get("ownerToken")).get().getId()).get();
        Player player2 = this.playerRepository.findById(this.userService.getUserByToken(map.get("opponentToken")).get().getId()).get();

        //initiate workers
        this.playerService.initiateWorkers(player1.getId());
        this.playerService.initiateWorkers(player2.getId());
        player1=this.playerRepository.findById(player1.getId()).get();
        player2=this.playerRepository.findById(player2.getId()).get();

        Assert.assertEquals(-1,player1.getWorkerList().get(0).findXPosition());
        Assert.assertEquals(-1,player1.getWorkerList().get(0).findYPosition());
        Assert.assertEquals(-1,player1.getWorkerList().get(1).findXPosition());
        Assert.assertEquals(-1,player1.getWorkerList().get(1).findYPosition());
        Assert.assertEquals(-1,player2.getWorkerList().get(0).findXPosition());
        Assert.assertEquals(-1,player2.getWorkerList().get(0).findYPosition());
        Assert.assertEquals(-1,player2.getWorkerList().get(1).findXPosition());
        Assert.assertEquals(-1,player2.getWorkerList().get(1).findYPosition());
        Assert.assertEquals(0,game.getField().getBuilding(3,0).getLevel());
        Assert.assertEquals(0,game.getField().getBuilding(4,0).getLevel());

        //replace field
        this.gameService.replaceField(game.getId());
        game = this.gameRepository.findById(game.getId()).get();
        player1=this.playerRepository.findById(player1.getId()).get();
        player2=this.playerRepository.findById(player2.getId()).get();

        Assert.assertEquals(0,player1.getWorkerList().get(0).findXPosition());
        Assert.assertEquals(0,player1.getWorkerList().get(0).findYPosition());
        Assert.assertEquals(1,player1.getWorkerList().get(1).findXPosition());
        Assert.assertEquals(0,player1.getWorkerList().get(1).findYPosition());
        Assert.assertEquals(0,player2.getWorkerList().get(0).findXPosition());
        Assert.assertEquals(4,player2.getWorkerList().get(0).findYPosition());
        Assert.assertEquals(1,player2.getWorkerList().get(1).findXPosition());
        Assert.assertEquals(4,player2.getWorkerList().get(1).findYPosition());
        Assert.assertEquals(3,game.getField().getBuilding(3,0).getLevel());
        Assert.assertEquals(4,game.getField().getBuilding(4,0).getLevel());
    }

    @Test
    @DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
    public void levelUp(){
        //set up two users
        Map<String,String> map = this.setUpTwoUsers();

        //created a game & set players
        Game newGame = this.createGameAndSetPlayers(map.get("ownerToken"),map.get("opponentToken"));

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
        //set up two users
        Map<String,String> map = this.setUpTwoUsers();

        //created a game
        Game game = this.createGameAndSetPlayers(map.get("ownerToken"),map.get("opponentToken"));

        //create build object
        Long buildId =this.gameService.createBuildObject(gameRepository.findById(game.getId()).get().getPlayers().get(0).getId(), 0,0);
        Assert.assertEquals(buildId, this.actionCommandRepository.findById(buildId).get().getId());
        Assert.assertEquals(this.gameRepository.findById(game.getId()).get().getPlayers().get(0).getId(), this.actionCommandRepository.findById(buildId).get().getPlayer().getId());
    }

    @Test
    @DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
    public void createMoveObjectTest(){
        //set up two users
        Map<String,String> map = this.setUpTwoUsers();

        //created a game & set players
        Game game = this.createGameAndSetPlayers(map.get("ownerToken"),map.get("opponentToken"));

        //create move object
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
        //set up two users
        Map<String,String> map = this.setUpTwoUsers();

        //created a game & set players
        Game game = this.createGameAndSetPlayers(map.get("ownerToken"),map.get("opponentToken"));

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

    @Test
    @DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
    public void wipeActionHistoryTest(){
        //set up two users
        Map<String,String> map = this.setUpTwoUsers();

        //created a game & set players
        Game game = this.createGameAndSetPlayers(map.get("ownerToken"),map.get("opponentToken"));

        //create move and build object
        Long moveId =this.gameService.createMoveObject(gameRepository.findById(game.getId()).get().getPlayers().get(0).getId(), 0,0, 1,1,0,1);
        Move move= (Move)this.actionCommandRepository.findById(moveId).get();
        Long buildId =this.gameService.createBuildObject(gameRepository.findById(game.getId()).get().getPlayers().get(0).getId(), 0,0);
        Build build = (Build) this.actionCommandRepository.findById(buildId).get();

        //add object to ActionHistory
        this.gameService.addCommandToHistory(move.getId(), this.gameRepository.findById(game.getId()).get().getId());
        this.gameService.addCommandToHistory(build.getId(), this.gameRepository.findById(game.getId()).get().getId());
        Assert.assertEquals(2,this.gameRepository.findById(game.getId()).get().getActionHistory().size());

        //wipe actionHistory
        this.gameService.wipeActionHistory(game.getId());
        Assert.assertEquals(0,this.gameRepository.findById(game.getId()).get().getActionHistory().size());

    }

    @Test
    @DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
    public void panWinCheckTest(){
        //set up two users
        Map<String,String> map = this.setUpTwoUsers();

        //created a game & set players
        Game game = this.createGameAndSetPlayers(map.get("ownerToken"),map.get("opponentToken"));

        //create move objects
        Long moveId =this.gameService.createMoveObject(gameRepository.findById(game.getId()).get().getPlayers().get(0).getId(), 0,0, 1,1,0,1);
        Long moveId2 =this.gameService.createMoveObject(gameRepository.findById(game.getId()).get().getPlayers().get(0).getId(), 2,0, 2,1,2,0);

        //check pan's winning condition
        Assert.assertTrue(this.gameService.panWinCheck(moveId2));
        Assert.assertFalse(this.gameService.panWinCheck(moveId));
    }

    @Test
    @DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
    public void moveWorkerTest(){
        Worker worker = new Worker();
        worker.setY(0);
        worker.setX(0);
        this.workerRepository.save(worker);

        Assert.assertEquals(0,worker.findYPosition());
        Assert.assertEquals(0,worker.findXPosition());

        //move worker to (99,99)
        this.gameService.moveWorker(worker.getId(),80,90);
        worker = this.workerRepository.findById(worker.getId()).get();

        Assert.assertEquals(80, worker.findXPosition());
        Assert.assertEquals(90,worker.findYPosition());
    }
}

