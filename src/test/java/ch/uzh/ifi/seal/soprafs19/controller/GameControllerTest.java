package ch.uzh.ifi.seal.soprafs19.controller;
import ch.uzh.ifi.seal.soprafs19.Application;
import ch.uzh.ifi.seal.soprafs19.constant.UserStatus;
import ch.uzh.ifi.seal.soprafs19.entity.Game;
import ch.uzh.ifi.seal.soprafs19.entity.Player;
import ch.uzh.ifi.seal.soprafs19.entity.User;
import ch.uzh.ifi.seal.soprafs19.entity.Worker;
import ch.uzh.ifi.seal.soprafs19.repository.GameRepository;
import ch.uzh.ifi.seal.soprafs19.repository.PlayerRepository;
import ch.uzh.ifi.seal.soprafs19.repository.UserRepository;
import ch.uzh.ifi.seal.soprafs19.repository.WorkerRepository;
import ch.uzh.ifi.seal.soprafs19.service.GameService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.json.JSONObject;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.junit4.SpringRunner;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import javax.transaction.Transactional;

import java.time.LocalDateTime;
import java.util.*;

import static org.hamcrest.core.IsNull.notNullValue;
import static org.hamcrest.core.IsEqual.equalTo;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;


@RunWith(SpringRunner.class)
@SpringBootTest(classes= Application.class)
@AutoConfigureMockMvc
@Transactional
public class GameControllerTest {

    @Autowired
    private MockMvc mvc;
    @Autowired
    private GameService gameService;
    @Autowired
    private GameRepository gameRepository;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private PlayerRepository playerRepository;
    @Autowired
    private WorkerRepository workerRepository;

    //auxiliary method to slimify our tests
    public Map<String, String> setUpTwoUsers() throws Exception{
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
    //auxiliary method to slimify our tests
    public void createAGame(String ownerToken, String opponentToken) throws Exception{
        this.mvc.perform(post("/games/")
                .contentType(MediaType.APPLICATION_JSON_UTF8)
                .content("{\"ownerId\": \"1\", \"opponentId\": \"2\",\"ownerToken\": \"" + ownerToken + "\", \"gameType\": \"BASIC\"}"))
                .andExpect(status().is(201));
    }
    //TODO: delete opponentToken if not needed in controller
    public void createAndStartAGame(String ownerToken, String opponentToken) throws Exception{
        //creating a game
        this.mvc.perform(post("/games/")
                .contentType(MediaType.APPLICATION_JSON_UTF8)
                .content("{\"ownerId\": \"1\", \"opponentId\": \"2\",\"ownerToken\": \"" + ownerToken + "\", \"gameType\": \"BASIC\"}"))
                .andExpect(status().is(201));

        //starting the game
        this.mvc.perform(post("/games/3")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"opponentId\": \"2\",\"opponentToken\": \"" + opponentToken+ "\"}"))
                .andExpect(status().is(202));
    }
    public void createAndStartAGameWithGods(String ownerToken, String opponentToken) throws Exception{
        //creating a game with Godpower
        this.mvc.perform(post("/games/")
                .contentType(MediaType.APPLICATION_JSON_UTF8)
                .content("{\"ownerId\": \"1\", \"opponentId\": \"2\",\"ownerToken\": \"" + ownerToken + "\", \"gameType\": \"GODPOWER\"}"))
                .andExpect(status().is(201));

        //starting the game
        this.mvc.perform(post("/games/3")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"opponentId\": \"2\",\"opponentToken\": \"" + opponentToken+ "\"}"))
                .andExpect(status().is(202));
    }

    public void setGodForPlayer(String playerId, String token, String god) throws Exception {
        this.mvc.perform(put("/games/3/gods")
                .contentType(MediaType.APPLICATION_JSON_UTF8)
                .content("{\"token\": \"" + token + "\", \"playerId\": \""+playerId+"\", \"godName\": "+ "\"" +god+ "\"" +"}"))
                .andExpect(status().is(200));

    }

    public void getAllPossibleMoves(String playerId, String workerId) throws Exception {
        this.mvc.perform(get("/games/3/workers")
                .contentType(MediaType.APPLICATION_JSON_UTF8)
                .param("playerId",playerId)
                .param("workerId",workerId))
                .andExpect(status().is(200));
    }

    public void getAllPossibleBuilds(String playerId, String workerId) throws Exception{
        this.mvc.perform(get("/games/3/buildings")
                .contentType(MediaType.APPLICATION_JSON_UTF8)
                .param("playerId", playerId)
                .param("workerId",workerId))
                .andExpect(status().is(200));
    }

    public void performMove(String playerId,String token, String dX, String dY, String workerId, int status) throws Exception {
        this.mvc.perform(put("/games/3/workers")
                .contentType(MediaType.APPLICATION_JSON_UTF8)
                .content("{\"playerId\": \"" +playerId+ "\", \"token\": \"" + token + "\", \"x\": \"" + dX + "\",\"y\": \""+dY+"\", \"workerId\": \""+workerId+"\"}"))
                .andExpect(status().is(status));
    }

    public void performBuild(String playerId,String token,String workerId, String x, String y, String buildDome, int status) throws Exception {
        this.mvc.perform(put("/games/3/buildings")
                .contentType(MediaType.APPLICATION_JSON_UTF8)
                .param("x", x)
                .param("y", y)
                .param("playerId", playerId)
                .param("buildDome",buildDome)
                .content("{\"playerId\": \"" +playerId+ "\", \"token\": \"" + token + "\", \"x\": \"" + x + "\",\"y\": \""+y+"\", \"workerId\": \""+workerId+"\",\"buildDome\": \""+buildDome+"\"}"))
                .andExpect(status().is(status));
    }

    public void setWorker(Long workerId, int x, int y) throws  Exception{
        Worker worker = workerRepository.findById(workerId).get();
        worker.move(x,y);
        workerRepository.save(worker);
        /*this.mvc.perform(post("/games/3/workers")
                .contentType(MediaType.APPLICATION_JSON_UTF8)
                .param("workerId", workerId)
                .param("x", x)
                .param("y", y))
                .andExpect(status().is(200));*/
    }

    public void setGods(Long playerId, String token, String godName1, String godName2) throws  Exception{

        List<String> godNames = new ArrayList<>();
        godNames.add(godName1);
        godNames.add(godName2);

        this.mvc.perform(post("/games/3/gods")
                .contentType(MediaType.APPLICATION_JSON_UTF8)
                .content("{\"playerId\": \"" +playerId+ "\", \"token\": \"" + token + "\", \"godNames\": [\"" + godName1 +"\",\"" + godName2 + "\"]}"))
                .andExpect(status().is(200));

    }
    public void loadQuickGame(String playerId, String token, int status)throws Exception{
        this.mvc.perform(put("/quickgame/3")
                .contentType(MediaType.APPLICATION_JSON_UTF8)
                .content("{\"playerId\": \"" + playerId+"\", \"token\": \"" + token + "\"}"))
                .andExpect(status().is(status));
    }

    @Test
    @DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
    public void getGames() throws Exception {
        //get no games
        this.mvc.perform(get("/games"))
                .andExpect(status().is(200));

        //set up two users
        Map<String,String> map = this.setUpTwoUsers();

        //create and accept a game
        this.createAGame(map.get("ownerToken"), map.get("opponentToken"));

        //get created game
        this.mvc.perform(get("/games"))
                .andExpect(status().is(200));

    }

    @Test
    @DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
    public void getGameById() throws Exception{
        //game does not exist
        this.mvc.perform(get("/games/3")
                .contentType(MediaType.APPLICATION_JSON_UTF8))
                .andExpect(status().is(404));

        //set up two users
        Map<String,String> map = this.setUpTwoUsers();

        //create a game
        this.createAGame(map.get("ownerToken"), map.get("opponentToken"));

        //get created game
        this.mvc.perform(get("/games/3")
                .contentType(MediaType.APPLICATION_JSON_UTF8))
                .andExpect(status().is(200));
    }

    @Test
    @DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
    public void addGame() throws Exception {
        Map<String, String> map = this.setUpTwoUsers();

        //create game
        this.createAGame(map.get("ownerToken"), map.get("opponentToken"));

        //create a game with non-existent opponent
        this.mvc.perform(post("/games")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"ownerId\": \"1\", \"opponentId\": \"0\",\"ownerToken\": \"" + map.get("ownerToken")+ "\", \"gameType\": \"BASIC\"}"))
                .andExpect(status().is(404));

        //wrong credentials
        String wrongToken2 = map.get("opponentToken");
        this.mvc.perform(post("/games")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"ownerId\": \"1\", \"opponentId\": \"2\",\"ownerToken\": \"" + wrongToken2+ "\", \"gameType\": \"BASIC\"}"))
                .andExpect(status().is(401));
    }

    @Test
    @DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
    public void startGame() throws Exception{
        Map<String, String> map = this.setUpTwoUsers();

        //create game
        this.createAGame(map.get("ownerToken"), map.get("opponentToken"));

        this.mvc.perform(post("/games/3")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"opponentId\": \"2\",\"opponentToken\": \"" + map.get("opponentToken")+ "\"}"))
                .andExpect(status().is(202));
    }

    @Test
    @DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
    public void abandonGame() throws Exception{
        Map<String, String> map = this.setUpTwoUsers();

        //create game
        this.createAGame(map.get("ownerToken"), map.get("opponentToken"));

        // decline challenge
        this.mvc.perform(delete("/games/3")
                .contentType(MediaType.APPLICATION_JSON_UTF8)
                .content("{\"userId\": \"2\",\"userToken\": \"" + map.get("opponentToken")+ "\"}"))
                .andExpect(status().is(200));

        //create and accept game
        this.createAndStartAGame(map.get("ownerToken"), map.get("opponentToken"));


        // abandon game with wrong token
        this.mvc.perform(delete("/games/4")
                .contentType(MediaType.APPLICATION_JSON_UTF8)
                .content("{\"userId\": \"1\",\"userToken\": \"" + map.get("opponentToken")+ "\"}"))
                .andExpect(status().is(401));

        // abandon game with correct token
        this.mvc.perform(delete("/games/4")
                .contentType(MediaType.APPLICATION_JSON_UTF8)
                .content("{\"userId\": \"2\",\"userToken\": \"" + map.get("opponentToken")+ "\"}"))
                .andExpect(status().is(200));

        //TODO: removed this check from abandonGame() endpoint. Why?
    }

    @Test
    @DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
    public void deletePlayers() throws Exception{
        Map<String, String> map = this.setUpTwoUsers();

        createAndStartAGame(map.get("ownerToken"), map.get("opponentToken"));

        Assert.assertTrue(playerRepository.findById((long)1).isPresent());

        this.mvc.perform(delete("/games/3/players")
                .contentType(MediaType.APPLICATION_JSON_UTF8)
                .content("{\"playerId\": \"1\",\"token\": \"" + map.get("ownerToken")+ "\"}"))
                .andExpect(status().is(200));

        Assert.assertTrue(playerRepository.findById((long)1).isEmpty());
    }

    @Test
    @DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
    public void setGodPlayer() throws Exception{
        Map<String, String> map = this.setUpTwoUsers();

        //Create and start a game with godpower
        this.createAndStartAGameWithGods(map.get("ownerToken"), map.get("opponentToken"));

        // set gods
        this.setGods((long)2,map.get("opponentToken"),"ATLAS", "ATHENA");

        //setting god for player1 automatically setts god for player2
        this.mvc.perform(put("/games/3/gods")
                .contentType(MediaType.APPLICATION_JSON_UTF8)
                .content("{\"token\": \"" + map.get("ownerToken") + "\", \"playerId\": \"1\", \"godName\": "+ "\"ATLAS\"" +"}"))
                .andExpect(status().is(200));
    }

    @Test
    @DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
    public void setMove() throws Exception{
        Map<String, String> map = this.setUpTwoUsers();
        //Create and start game
        this.createAndStartAGame(map.get("ownerToken"), map.get("opponentToken"));

        Optional<Game> game = this.gameRepository.findById((long)3);
        Player player1 = game.get().getPlayers().get(0);
        player1.getWorkerList().get(0).move(0,0);


        this.performMove("1",map.get("ownerToken"),"1","1", "4", 200);

    }

    @Test
    @DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
    public void quickGame() throws Exception{
        Map<String,String> map = this.setUpTwoUsers();

        //create and start a game
        this.createAndStartAGame(map.get("ownerToken"), map.get("opponentToken"));

        this.mvc.perform(put("/quickgame/3")
                .contentType(MediaType.APPLICATION_JSON_UTF8)
                .content("{\"playerId\": \"1\", \"token\": \"" + map.get("ownerToken") + "\"}"))
                .andExpect(status().is(200));
    }

    @Test
    @DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
    public void changeTurn() throws Exception{
        Map<String,String> map = this.setUpTwoUsers();

        //create and start a game
        this.createAndStartAGame(map.get("ownerToken"), map.get("opponentToken"));

        //change turn
        this.mvc.perform(put("/games/3/currentPlayer")
                .contentType(MediaType.APPLICATION_JSON_UTF8)
                .content("{\"playerId\": \"2\" ,\"token\": \"" + map.get("opponentToken")+"\"}"))
                .andExpect(status().is(200))
                .andExpect(jsonPath("$.currentPlayer", equalTo(1)));
    }

    @Test
    @DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
    public void putLevelUp() throws Exception{
        Map<String,String> map = this.setUpTwoUsers();

        //create and start a game
        this.createAndStartAGame(map.get("ownerToken"), map.get("opponentToken"));

        //set field
        this.loadQuickGame("1",map.get("ownerToken"),200);

        Optional<Game> game = this.gameRepository.findById((long)3);
        Player player1 = game.get().getPlayers().get(0);
        player1.getWorkerList().get(0).move(2,4);
        player1.getWorkerList().get(1).move(3,1);
        Player player2 = game.get().getPlayers().get(1);
        player2.getWorkerList().get(0).move(4,1);
        player2.getWorkerList().get(1).move(0,1);


        //perform build
        this.performBuild("2",map.get("opponentToken"),"7","1", "2", "false",200);
    }

    @Test
    @DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
    public void gameOver() throws Exception {
        Map<String,String> map = this.setUpTwoUsers();

        //create and start a game
        this.createAndStartAGame(map.get("ownerToken"), map.get("opponentToken"));

        //set field
        this.loadQuickGame("1",map.get("ownerToken"),200);

        Optional<Game> game = this.gameRepository.findById((long)3);
        Player player1 = game.get().getPlayers().get(0);
        player1.getWorkerList().get(0).move(2,4);
        player1.getWorkerList().get(1).move(3,1);
        Player player2 = game.get().getPlayers().get(1);
        player2.getWorkerList().get(0).move(4,1);
        player2.getWorkerList().get(1).move(0,4);

        //winning conditions
        // 1) move player1's worker and build on position (1,4) --> player 2 cannot move his workers anymore
        this.performMove("1",map.get("ownerToken"),"2","3", "4", 200);

        this.performBuild("1",map.get("ownerToken"),"4","1", "4", "false",202);

        // 2) move one of the worker of player 1 on level 3
        this.performMove("1",map.get("ownerToken"),"1","3", "4", 202);
    }

    @Test
    @DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
    public void gameOverGodPower() throws Exception{
        Map<String,String> map = this.setUpTwoUsers();

        this.createAndStartAGameWithGods(map.get("ownerToken"), map.get("opponentToken"));

        // set gods
        this.setGods((long)2,map.get("opponentToken"),"PAN", "ATHENA");

        //set god for player 1 and 2
        this.setGodForPlayer("1", map.get("ownerToken"), "PAN");


        //set field
        Optional<Game> game = this.gameRepository.findById((long)3);
        game.get().getField().getBuilding(2,0).setLevel(2);
        game.get().getField().getBuilding(3,0).setLevel(3);
        game.get().getField().getBuilding(3,1).setLevel(4);
        game.get().getField().getBuilding(2,1).setLevel(4);
        game.get().getField().getBuilding(1,1).setLevel(1);
        game.get().getField().getBuilding(0,1).setLevel(2);
        game.get().getField().getBuilding(0,2).setLevel(1);

        this.setWorker((long)4, 0, 0);
        this.setWorker((long)5, 2,0);
        this.setWorker((long)6, 0,2 );
        this.setWorker((long)7, 1, 4);

        //special winning condition for player1: moving straight two level down
        this.performMove("1",map.get("ownerToken"),"1","0", "5", 202);


        //special winning condition for player2: moving 1 level up, if player1 workers cannot move horizontal, player2 wins
        this.performMove("2",map.get("opponentToken"),"0","1", "6", 200);
        this.performBuild("2",map.get("opponentToken"),"6","0", "2", "false",202);
    }

    @Test
    @DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
    public void getAllPossibleMovesAndBuilds() throws Exception{
        Map<String,String> map = this.setUpTwoUsers();

        //create and start a game
        this.createAndStartAGame(map.get("ownerToken"), map.get("opponentToken"));

        //set field
        this.loadQuickGame("1",map.get("ownerToken"), 200);

        Optional<Game> game = this.gameRepository.findById((long)3);
        Player player1 = game.get().getPlayers().get(0);
        player1.getWorkerList().get(0).move(2,4);
        player1.getWorkerList().get(1).move(3,1);
        Player player2 = game.get().getPlayers().get(1);
        player2.getWorkerList().get(0).move(4,1);
        player2.getWorkerList().get(1).move(0,4);

        //get all possible moves
        this.getAllPossibleMoves("1", "4");

        //get all possible builds
        this.getAllPossibleBuilds("1", "4");
    }

    @Test
    @DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
    public void getAllPossibleMovesAndBuildsAtlas() throws Exception{
        Map<String,String> map = this.setUpTwoUsers();

        //create and start a game
        this.createAndStartAGameWithGods(map.get("ownerToken"), map.get("opponentToken"));

        // set gods
        this.setGods((long)2,map.get("opponentToken"),"ATLAS", "ATHENA");

        //chooseGod
        //set god for player 1 and player 2
        this.setGodForPlayer("2",map.get("opponentToken"),"ATLAS");

        //set field
        this.loadQuickGame("2",map.get("opponentToken"),200);

        Optional<Game> game = this.gameRepository.findById((long)3);
        Player player1 = game.get().getPlayers().get(0);
        player1.getWorkerList().get(0).move(0,0);
        player1.getWorkerList().get(1).move(1,0);

        Player player2 = game.get().getPlayers().get(1);
        player2.getWorkerList().get(0).move(1,4);
        player2.getWorkerList().get(1).move(0,4);

        player2.getGod().findLegalActionsAtBeginning(game.get());
        Assert.assertTrue(game.get().getLegalActions().size() == 1 && game.get().getLegalActions().get(0).equals("MOVE"));

        //get all possible moves
        this.getAllPossibleMoves("2","7");

        this.performMove("2",map.get("opponentToken"),"2","3", "7", 200);
        Assert.assertTrue(game.get().getLegalActions().size() == 1 && game.get().getLegalActions().get(0).equals("BUILD"));

        //get all possible builds
        this.getAllPossibleBuilds("2", "7");

        // player with god athena moves up
        this.performMove("1",map.get("ownerToken"),"1","1", "4", 200);

        //get all possible moves
        this.getAllPossibleMoves("2","7");

    }

    @Test
    @DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
    public void getAllPossibleMovesAndBuildsDemeter() throws Exception{
        Map<String,String> map = this.setUpTwoUsers();

        //create and start a game
        this.createAndStartAGameWithGods(map.get("ownerToken"), map.get("opponentToken"));

        // set gods
        this.setGods((long)2,map.get("opponentToken"),"DEMETER", "ATHENA");

        //chooseGod
        //set god for player 1 and 2
        this.setGodForPlayer("2",map.get("opponentToken"),"DEMETER");


        //set field
        this.loadQuickGame("2",map.get("opponentToken"),200);

        Optional<Game> game = this.gameRepository.findById((long)3);
        Player player1 = game.get().getPlayers().get(0);
        player1.getWorkerList().get(0).move(0,0);
        player1.getWorkerList().get(1).move(1,0);
        Player player2 = game.get().getPlayers().get(1);
        player2.getWorkerList().get(0).move(0,4);
        player2.getWorkerList().get(1).move(1,4);

        player2.getGod().findLegalActionsAtBeginning(game.get());
        Assert.assertTrue(game.get().getLegalActions().size() == 1 && game.get().getLegalActions().get(0).equals("MOVE"));

        //get all possible moves
        this.getAllPossibleMoves("2","7");

        // perform move
        this.performMove("2",map.get("opponentToken"),"2","3", "7", 200);

        Assert.assertTrue(game.get().getLegalActions().size() == 1 && game.get().getLegalActions().get(0).equals("BUILD"));

        //get all possible builds
        this.getAllPossibleBuilds("2", "7");

        // perform first build
        this.performBuild("2",map.get("opponentToken"),"7","3", "2", "false",200);

        Assert.assertTrue(game.get().getLegalActions().size() == 2 && game.get().getLegalActions().get(0).equals("BUILD") && game.get().getLegalActions().get(1).equals("FINISH"));

        //get all possible builds for optional second build
        this.getAllPossibleBuilds("2", "7");

        // perform second build
        this.performBuild("2",map.get("opponentToken"),"7","2", "2", "false",200);

        Assert.assertTrue(game.get().getLegalActions().size() == 1 && game.get().getLegalActions().get(0).equals("FINISH"));

        // player with god athena moves up
        this.performMove("1",map.get("ownerToken"),"1","1", "4", 200);

        //get all possible moves after athena moved up
        this.getAllPossibleMoves("2","7");
    }

    @Test
    @DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
    public void getAllPossibleMovesAndBuildsArtemis() throws Exception{
        Map<String,String> map = this.setUpTwoUsers();

        //create and start a game
        this.createAndStartAGameWithGods(map.get("ownerToken"), map.get("opponentToken"));

        // set gods
        this.setGods((long)2,map.get("opponentToken"),"ARTEMIS", "ATHENA");


        //chooseGod
        //set god for player 1 & 2
        this.setGodForPlayer("2",map.get("opponentToken"),"ARTEMIS");

        //set field
        this.loadQuickGame("2", map.get("opponentToken"),200);

        Optional<Game> game = this.gameRepository.findById((long)3);
        Player player1 = game.get().getPlayers().get(0);
        player1.getWorkerList().get(0).move(0,0);
        player1.getWorkerList().get(1).move(1,0);
        Player player2 = game.get().getPlayers().get(1);
        player2.getWorkerList().get(0).move(0,4);
        player2.getWorkerList().get(1).move(1,4);

        player2.getGod().findLegalActionsAtBeginning(game.get());
        Assert.assertTrue(game.get().getLegalActions().size() == 1 && game.get().getLegalActions().get(0).equals("MOVE"));

        //get all possible moves
        this.getAllPossibleMoves("2","7");

        //perform first move
        this.performMove("2",map.get("opponentToken"),"2","3", "7", 200);

        Assert.assertTrue(game.get().getLegalActions().size() == 2 && game.get().getLegalActions().get(0).equals("MOVE") && game.get().getLegalActions().get(1).equals("BUILD"));

        //get all possible moves for optional second move
        this.getAllPossibleMoves("2","7");

        this.performMove("2",map.get("opponentToken"),"2","2", "7", 200);
        Assert.assertTrue(game.get().getLegalActions().size() == 1 && game.get().getLegalActions().get(0).equals("BUILD"));

        // perform first build
        this.performBuild("2",map.get("opponentToken"),"7","3", "2", "false",200);
        Assert.assertTrue(game.get().getLegalActions().size() == 1 && game.get().getLegalActions().get(0).equals("FINISH"));

        // player with god athena moves up
        this.performMove("1",map.get("ownerToken"),"1","1", "4", 200);

        //get all possible moves after opponent with god ATHENA moved up
        this.getAllPossibleMoves("2","7");
    }

    @Test
    @DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
    public void getAllPossibleMovesAndBuildsApollo() throws Exception{
        Map<String,String> map = this.setUpTwoUsers();

        //create and start a game
        this.createAndStartAGameWithGods(map.get("ownerToken"), map.get("opponentToken"));

        // set gods
        this.setGods((long)2,map.get("opponentToken"),"APOLLO", "ATHENA");

        //chooseGod
        //set god for player 1 & 2
        this.setGodForPlayer("2",map.get("opponentToken"),"APOLLO");

        //set field
        this.loadQuickGame("2", map.get("opponentToken"),200);

        Optional<Game> game = this.gameRepository.findById((long)3);
        Player player1 = game.get().getPlayers().get(0);
        player1.getWorkerList().get(0).move(0,0);
        player1.getWorkerList().get(1).move(2,3);

        Player player2 = game.get().getPlayers().get(1);
        player2.getWorkerList().get(0).move(0,4);
        player2.getWorkerList().get(1).move(1,4);

        player2.getGod().findLegalActionsAtBeginning(game.get());
        Assert.assertTrue(game.get().getLegalActions().size() == 1 && game.get().getLegalActions().get(0).equals("MOVE"));

        //get all possible moves
        this.getAllPossibleMoves("2","7");

        //perform first move
        this.performMove("2",map.get("opponentToken"),"2","3", "7", 200);
        Assert.assertTrue(game.get().getLegalActions().size() == 1 && game.get().getLegalActions().get(0).equals("BUILD"));

        //get all possible builds
        this.getAllPossibleBuilds("2", "7");

        this.performBuild("2",map.get("opponentToken"),"7","3", "3", "false",200);
        Assert.assertTrue(game.get().getLegalActions().size() == 1 && game.get().getLegalActions().get(0).equals("FINISH"));

        //opponent performs move with Godpower ATHENA
        this.performMove("1",map.get("ownerToken"),"1","1", "4", 200);

        //get all possible moves after opponent with god ATHENA moved up
        this.getAllPossibleMoves("2","7");
    }

    @Test
    @DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
    public void getAllPossibleMovesAndBuildsAthena() throws Exception{
        Map<String,String> map = this.setUpTwoUsers();

        //create and start a game
        this.createAndStartAGameWithGods(map.get("ownerToken"), map.get("opponentToken"));

        // set gods
        this.setGods((long)2,map.get("opponentToken"),"ATHENA", "ATLAS");

        //chooseGod
        //set god for player 1
        this.setGodForPlayer("2",map.get("opponentToken"),"ATHENA");

        //set field
        this.loadQuickGame("2",map.get("opponentToken"),200);

        Optional<Game> game = this.gameRepository.findById((long)3);
        Player player1 = game.get().getPlayers().get(0);
        player1.getWorkerList().get(0).move(1,0);
        player1.getWorkerList().get(1).move(3,1);
        Player player2 = game.get().getPlayers().get(1);
        player2.getWorkerList().get(0).move(1,1);
        player2.getWorkerList().get(1).move(1,4);

        player2.getGod().findLegalActionsAtBeginning(game.get());
        Assert.assertTrue(game.get().getLegalActions().size() == 1 && game.get().getLegalActions().get(0).equals("MOVE"));

        //get all possible moves
        this.getAllPossibleMoves("2","7");

        //perform first move
        this.performMove("2",map.get("opponentToken"),"2","3", "7", 200);
        Assert.assertTrue(game.get().getLegalActions().size() == 1 && game.get().getLegalActions().get(0).equals("BUILD"));

        //get all possible builds
        this.getAllPossibleBuilds("2", "7");

        //perform build
        this.performBuild("2",map.get("opponentToken"),"7","3", "3", "false",200);
        Assert.assertTrue(game.get().getLegalActions().size() == 1 && game.get().getLegalActions().get(0).equals("FINISH"));
    }

    @Test
    @DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
    public void setWorkers() throws Exception{
        Map<String,String> map = this.setUpTwoUsers();

        //create and start a game
        this.createAndStartAGame(map.get("ownerToken"), map.get("opponentToken"));

        this.setWorker((long)4,0,0);
        this.setWorker((long)5,1,0);
        this.setWorker((long)7,0,4);
        this.setWorker((long)8,1,4);
    }

    @Test
    @DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
    public void getAllPossibleMovesAndBuildsHephaestus() throws Exception {
        Map<String, String> map = this.setUpTwoUsers();

        //create and start a game
        this.createAndStartAGameWithGods(map.get("ownerToken"), map.get("opponentToken"));

        // set gods
        this.setGods((long)2,map.get("opponentToken"),"HEPHAESTUS", "ATHENA");

        //chooseGod
        //set god for player 1
        this.setGodForPlayer("1", map.get("ownerToken"), "HEPHAESTUS");

        this.setWorker((long)4,0,0);
        this.setWorker((long)5,1,0);
        this.setWorker((long)6,0,4);
        this.setWorker((long)7,1,4);

        this.getAllPossibleMoves("1", "4");
        this.getAllPossibleBuilds("1","4");

        Optional<Game> game = this.gameRepository.findById((long)3);
        Player player1 = game.get().getPlayers().get(0);

        player1.getGod().findLegalActionsAtBeginning(game.get());
        Assert.assertTrue(game.get().getLegalActions().size() == 1 && game.get().getLegalActions().get(0).equals("MOVE"));

        //perform move
        this.performMove("1",map.get("ownerToken"),"0","1", "4", 200);

        Assert.assertTrue(game.get().getLegalActions().size() == 1 && game.get().getLegalActions().get(0).equals("BUILD"));

        this.performBuild("1",map.get("ownerToken"),"4","0", "0", "false",200);
        Assert.assertTrue(game.get().getLegalActions().size() == 2 && game.get().getLegalActions().get(0).equals("BUILD") && game.get().getLegalActions().get(1).equals("FINISH"));

        this.performBuild("1",map.get("ownerToken"),"4","0", "0", "false",200);
        Assert.assertTrue(game.get().getLegalActions().size() == 1 && game.get().getLegalActions().get(0).equals("FINISH"));
    }


    @Test
    @DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
    public void getAllPossibleMovesAndBuildsHermes() throws Exception {
        Map<String, String> map = this.setUpTwoUsers();

        //create and start a game
        this.createAndStartAGameWithGods(map.get("ownerToken"), map.get("opponentToken"));

        // set gods
        this.setGods((long)2,map.get("opponentToken"),"HERMES", "ATHENA");

        //chooseGod
        //set god for player 1
        this.setGodForPlayer("1", map.get("ownerToken"), "HERMES");

        this.setWorker((long)4, 0, 0);
        this.setWorker((long)5, 0, 4);
        this.setWorker((long)6, 1, 0);
        this.setWorker((long)7, 1, 4);

        this.getAllPossibleMoves("1", "4");
        this.getAllPossibleBuilds("1", "4");

        Optional<Game> game = this.gameRepository.findById((long) 3);
        Player player1 = game.get().getPlayers().get(0);

        player1.getGod().findLegalActionsAtBeginning(game.get());
        Assert.assertTrue(game.get().getLegalActions().size() == 2 && game.get().getLegalActions().get(0).equals("MOVE") && game.get().getLegalActions().get(1).equals("BUILD"));

        //perform move
        this.performMove("1",map.get("ownerToken"),"0","1", "4", 200);
        Assert.assertTrue(game.get().getLegalActions().size() == 2 && game.get().getLegalActions().get(0).equals("MOVE") && game.get().getLegalActions().get(1).equals("BUILD"));

        this.getAllPossibleMoves("1", "4");

        this.performBuild("1",map.get("ownerToken"),"4","0", "0", "false",200);
        Assert.assertTrue(game.get().getLegalActions().size() == 1 && game.get().getLegalActions().get(0).equals("FINISH"));

        // player 2
        Player player2 = game.get().getPlayers().get(1);
        game.get().getField().getBuilding(4,4).setLevel(1);

        this.getAllPossibleMoves("2", "6");
        player2.getGod().findLegalActionsAtBeginning(game.get());
        Assert.assertTrue(game.get().getLegalActions().size() == 1 && game.get().getLegalActions().get(0).equals("MOVE"));

        this.performMove("2",map.get("opponentToken"),"0","0", "6", 200);
        Assert.assertTrue(game.get().getLegalActions().size() == 1 && game.get().getLegalActions().get(0).equals("BUILD"));
    }

    @Test
    @DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
    public void getAllPossibleMovesAndBuildsMinotaur() throws Exception {
        Map<String, String> map = this.setUpTwoUsers();

        //create and start a game
        this.createAndStartAGameWithGods(map.get("ownerToken"), map.get("opponentToken"));

        // set gods
        this.setGods((long)2,map.get("opponentToken"),"MINOTAUR", "ATHENA");

        //chooseGod
        //set god for player 1
        this.setGodForPlayer("1", map.get("ownerToken"), "MINOTAUR");


        this.setWorker((long)4, 0, 0);
        this.setWorker((long)5, 0, 4);
        this.setWorker((long)6, 1, 0);
        this.setWorker((long)7, 1, 4);

        this.getAllPossibleMoves("1", "4");
        this.getAllPossibleBuilds("1", "4");

        Optional<Game> game = this.gameRepository.findById((long) 3);
        Player player1 = game.get().getPlayers().get(0);

        player1.getGod().findLegalActionsAtBeginning(game.get());
        Assert.assertTrue(game.get().getLegalActions().size() == 1 && game.get().getLegalActions().get(0).equals("MOVE"));

        this.performMove("1",map.get("ownerToken"),"0","1", "4", 200);
        Assert.assertTrue(game.get().getLegalActions().size() == 1 && game.get().getLegalActions().get(0).equals("BUILD"));

        this.performBuild("1",map.get("ownerToken"),"4","0", "0", "false",200);
        Assert.assertTrue(game.get().getLegalActions().size() == 1 && game.get().getLegalActions().get(0).equals("FINISH"));

    }

    @Test
    @DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
    public void getAllPossibleMovesAndBuildsPan() throws Exception {
        Map<String, String> map = this.setUpTwoUsers();

        //create and start a game
        this.createAndStartAGameWithGods(map.get("ownerToken"), map.get("opponentToken"));

        // set gods
        this.setGods((long)2,map.get("opponentToken"),"PAN", "ATHENA");

        //chooseGod
        //set god for player 1 & 2
        this.setGodForPlayer("2", map.get("opponentToken"), "PAN");


        this.setWorker((long)4, 0, 0);
        this.setWorker((long)5, 0, 4);
        this.setWorker((long)6, 1, 0);
        this.setWorker((long)7, 1, 4);

        this.getAllPossibleMoves("1", "4");
        this.getAllPossibleBuilds("1", "4");

        Optional<Game> game = this.gameRepository.findById((long) 3);
        Player player1 = game.get().getPlayers().get(0);

        player1.getGod().findLegalActionsAtBeginning(game.get());
        Assert.assertTrue(game.get().getLegalActions().size() == 1 && game.get().getLegalActions().get(0).equals("MOVE"));

        this.performMove("1",map.get("ownerToken"),"0","1", "4", 200);
        Assert.assertTrue(game.get().getLegalActions().size() == 1 && game.get().getLegalActions().get(0).equals("BUILD"));

        this.performBuild("1",map.get("ownerToken"),"4","0", "0", "false",200);
        Assert.assertTrue(game.get().getLegalActions().size() == 1 && game.get().getLegalActions().get(0).equals("FINISH"));

        game.get().getField().getBuilding(0,0).setLevel(3);
        Player player2 = game.get().getPlayers().get(1);
        player2.getGod().findLegalActionsAtBeginning(game.get());
        Assert.assertTrue(game.get().getLegalActions().size() == 1 && game.get().getLegalActions().get(0).equals("MOVE"));

        game.get().getField().getBuilding(1,0).setLevel(2);
        game.get().getField().getBuilding(0,0).setLevel(0);
        this.performMove("2",map.get("opponentToken"),"0","0", "6", 202);
    }

    @Test
    @DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
    public void getAllPossibleMovesAndBuildsPrometheus() throws Exception {
        Map<String, String> map = this.setUpTwoUsers();

        //create and start a game
        this.createAndStartAGameWithGods(map.get("ownerToken"), map.get("opponentToken"));

        // set gods
        this.setGods((long)2,map.get("opponentToken"),"PROMETHEUS", "ATHENA");

        //chooseGod
        //set god for player 1 & 2
        this.setGodForPlayer("1", map.get("ownerToken"), "PROMETHEUS");

        this.setWorker((long)4, 1, 0);
        this.setWorker((long)5, 0, 4);
        this.setWorker((long)6, 0, 0);
        this.setWorker((long)7, 1, 4);

        this.getAllPossibleMoves("1", "4");
        this.getAllPossibleBuilds("1", "4");

        Optional<Game> game = this.gameRepository.findById((long) 3);
        Player player1 = game.get().getPlayers().get(0);

        player1.getGod().findLegalActionsAtBeginning(game.get());
        Assert.assertTrue(game.get().getLegalActions().size() == 2 && game.get().getLegalActions().get(0).equals("MOVE")&& game.get().getLegalActions().get(1).equals("BUILD"));

        this.performBuild("1",map.get("ownerToken"),"4","0", "0", "false",200);
        Assert.assertTrue(game.get().getLegalActions().size() == 1 && game.get().getLegalActions().get(0).equals("MOVE"));

        this.getAllPossibleMoves("1", "4");

        this.performMove("1",map.get("ownerToken"),"2","0", "4", 200);
        Assert.assertTrue(game.get().getLegalActions().size() == 1 && game.get().getLegalActions().get(0).equals("BUILD"));

        this.performBuild("1",map.get("ownerToken"),"4","2", "1", "false",200);
        Assert.assertTrue(game.get().getLegalActions().size() == 1 && game.get().getLegalActions().get(0).equals("FINISH"));


        game.get().getField().getBuilding(3,0).setLevel(1);
        /*Player player2 = game.get().getPlayers().get(1);*/
        player1.getGod().findLegalActionsAtBeginning(game.get());
        Assert.assertTrue(game.get().getLegalActions().size() == 2 && game.get().getLegalActions().get(0).equals("MOVE")&& game.get().getLegalActions().get(1).equals("BUILD"));

        this.performMove("1",map.get("ownerToken"),"3","0", "4", 200);
        Assert.assertTrue(game.get().getLegalActions().size() == 1 && game.get().getLegalActions().get(0).equals("BUILD"));
    }
}
