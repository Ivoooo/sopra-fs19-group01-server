package ch.uzh.ifi.seal.soprafs19.controller;


import ch.uzh.ifi.seal.soprafs19.Application;
import ch.uzh.ifi.seal.soprafs19.constant.GameStatus;
import ch.uzh.ifi.seal.soprafs19.constant.UserStatus;
import ch.uzh.ifi.seal.soprafs19.controller.UserController;
import ch.uzh.ifi.seal.soprafs19.entity.Field;
import ch.uzh.ifi.seal.soprafs19.entity.Game;
import ch.uzh.ifi.seal.soprafs19.entity.Player;
import ch.uzh.ifi.seal.soprafs19.entity.User;
import ch.uzh.ifi.seal.soprafs19.repository.GameRepository;
import ch.uzh.ifi.seal.soprafs19.repository.UserRepository;
import ch.uzh.ifi.seal.soprafs19.service.GameService;
import ch.uzh.ifi.seal.soprafs19.service.UserService;
import com.fasterxml.jackson.core.json.UTF8JsonGenerator;
import org.json.JSONArray;
import org.json.JSONObject;
import org.junit.Ignore;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.junit4.SpringRunner;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.ResultActions;

import javax.transaction.Transactional;

import java.nio.charset.Charset;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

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

    //auxiliary method to slimify our tests
    public Map<String, String> setUpTwoUsers() throws Exception{
        //create 2 users
        this.mvc.perform(post("/users")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"username\": \"testUser\", \"password\": \"testPassword\"}"));

        this.mvc.perform(post("/users")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"username\": \"testUser2\", \"password\": \"testPassword\"}"));

        //get user
        MvcResult result =
                this.mvc.perform(get("/users/1"))
                        .andExpect(status().is(200))
                        .andExpect(jsonPath("$._links", notNullValue()))
                        .andExpect(jsonPath("$.username", equalTo("testUser")))
                        .andReturn();

        String jsonAsString = result.getResponse().getContentAsString();

        JSONObject jsonObj1 = new JSONObject(jsonAsString);
        String ownerToken = jsonObj1.getString("token");

        MvcResult result2 =
                this.mvc.perform(get("/users/2"))
                        .andExpect(status().is(200))
                        .andExpect(jsonPath("$._links", notNullValue()))
                        .andExpect(jsonPath("$.username", equalTo("testUser2")))
                        .andReturn();

        String jsonAsString2 = result2.getResponse().getContentAsString();

        JSONObject jsonObjSecond = new JSONObject(jsonAsString2);
        String opponentToken = jsonObjSecond.getString("token");

        Map<String, String> map = new HashMap<String, String>();
        map.put("opponentToken", opponentToken);
        map.put("ownerToken", ownerToken);
        return map;
    }
    //auxiliary method to slimify our tests
    public void createAGame(String ownerToken, String opponentToken) throws Exception{
        this.mvc.perform(post("/games/")
                .contentType(MediaType.APPLICATION_JSON_UTF8)
                .param("ownerId", "1")
                .param("opponentId", "2")
                .content("{\"ownerToken\": \"" + ownerToken + "\", \"gameType\": \"BASIC\"}"))
                .andExpect(status().is(201));
    }
    //TODO: delete opponentToken if not needed in controller
    public void createAndStartAGame(String ownerToken, String opponentToken) throws Exception{
        //creating a game
        this.mvc.perform(post("/games/")
                .contentType(MediaType.APPLICATION_JSON_UTF8)
                .param("ownerId", "1")
                .param("opponentId", "2")
                .content("{\"ownerToken\": \"" + ownerToken + "\", \"gameType\": \"BASIC\"}"))
                .andExpect(status().is(201));

        //starting the game
        this.mvc.perform(post("/games/3")
                .contentType(MediaType.APPLICATION_JSON)
                .param("opponentId", "2"))
                .andExpect(status().is(202));
    }
    public void createAndStartAGameWithGods(String ownerToken, String opponentToken) throws Exception{
        //creating a game with Godpower
        this.mvc.perform(post("/games/")
                .contentType(MediaType.APPLICATION_JSON_UTF8)
                .param("ownerId", "1")
                .param("opponentId", "2")
                .content("{\"ownerToken\": \"" + ownerToken + "\", \"gameType\": \"GODPOWER\"}"))
                .andExpect(status().is(201));

        //starting the game
        this.mvc.perform(post("/games/3")
                .contentType(MediaType.APPLICATION_JSON)
                .param("opponentId", "2"))
                .andExpect(status().is(202));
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

        String notExistingToken = "98b440ef-8482-14ca-aaf8-ae81a92bb44a";
        //create a game with non-existent opponent
        this.mvc.perform(post("/games")
                .contentType(MediaType.APPLICATION_JSON)
                .param("ownerId", "1")
                .param("opponentId", "0")
                .content("{ \"ownerToken\": \"" + map.get("ownerToken") + "\", \"gameType\": \"BASIC\"}"))
                .andExpect(status().is(404));

        //wrong credentials
        String wrongToken2 = map.get("opponentToken");
        this.mvc.perform(post("/games")
                .contentType(MediaType.APPLICATION_JSON)
                .param("ownerId", "1")
                .param("opponentId", "2")
                .content("{\"ownerToken\": \"" + wrongToken2+ "\", \"gameType\": \"BASIC\"}"))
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
                .param("opponentId", "2"))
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
                .param("userId", "2")
                .content("{\"userToken\": \""+map.get("opponentToken") +"\"}"))
                .andExpect(status().is(200));

        //create and accept game
        this.createAndStartAGame(map.get("ownerToken"), map.get("opponentToken"));


        // abandon game with wrong token
        this.mvc.perform(delete("/games/4")
                .contentType(MediaType.APPLICATION_JSON_UTF8)
                .param("userId","1")
                .content("{\"userToken\": \""+map.get("opponentToken") +"\"}"))
                .andExpect(status().is(401));

        // abandon game with correct token
        this.mvc.perform(delete("/games/4")
                .contentType(MediaType.APPLICATION_JSON_UTF8)
                .param("userId","2")
                .content("{\"userToken\": \""+map.get("opponentToken") +"\"}"))
                .andExpect(status().is(200));

        //abandon abandoned game
        this.mvc.perform(delete("/games/3")
                .contentType(MediaType.APPLICATION_JSON_UTF8)
                .param("userId","2")
                .content("{\"userToken\": \""+map.get("opponentToken") +"\"}"))
                .andExpect(status().is(400));
    }

    @Test
    @DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
    public void setGodForPlayer() throws Exception{
        Map<String, String> map = this.setUpTwoUsers();

        //Create and start a game with godpower
        this.createAndStartAGameWithGods(map.get("ownerToken"), map.get("opponentToken"));

        //set god for player 1
        this.mvc.perform(put("/games/3/gods")
                .contentType(MediaType.APPLICATION_JSON_UTF8)
                .param("playerId", "1")
                .content("{\"userToken\": \"" + map.get("ownerToken") + "\", \"godName\": \"ATLAS\"}"))
                .andExpect(status().is(200));

        //set god for player 2
        this.mvc.perform(put("/games/3/gods")
                .contentType(MediaType.APPLICATION_JSON_UTF8)
                .param("playerId", "2")
                .content("{\"userToken\": \"" + map.get("opponentToken") + "\", \"godName\": \"ATLAS\"}"))
                .andExpect(status().is(200));
    }

    @Test
    @DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
    public void setMove() throws Exception{
        Map<String, String> map = this.setUpTwoUsers();
        //Create and start game
        this.createAndStartAGame(map.get("ownerToken"), map.get("opponentToken"));

        this.mvc.perform(put("/games/3/workers")
                .contentType(MediaType.APPLICATION_JSON_UTF8)
                .param("playerId", "1")
                .param("x", "1")
                .param("y", "1")
                .content("{\"id\": \"4\", \"x\": \"0\", \"y\": \"0\"}"))
                .andExpect(status().is(200));

    }

    @Test
    @DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
    public void quickGame() throws Exception{
        Map<String,String> map = this.setUpTwoUsers();

        //create and start a game
        this.createAndStartAGame(map.get("ownerToken"), map.get("opponentToken"));

        this.mvc.perform(get("/quickgame/3")
                .contentType(MediaType.APPLICATION_JSON_UTF8))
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
                .param("userId", "2")
                .content("{\"userToken\": \"" + map.get("opponentToken")+"\"}"))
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
        this.mvc.perform(get("/quickgame/3")
                .contentType(MediaType.APPLICATION_JSON_UTF8))
                .andExpect(status().is(200));

        Optional<Game> game = this.gameRepository.findById((long)3);
        Player player1 = game.get().getPlayers().get(0);
        player1.getWorkerList().get(0).move(2,4);
        player1.getWorkerList().get(1).move(3,1);
        Player player2 = game.get().getPlayers().get(1);
        player2.getWorkerList().get(0).move(4,1);
        player2.getWorkerList().get(1).move(0,1);

        this.mvc.perform(put("/games/3/buildings")
                .contentType(MediaType.APPLICATION_JSON_UTF8)
                .param("x", "1")
                .param("y", "2")
                .param("playerId", "2")
                .param("buildDome","false"))
                .andExpect(status().is(200));
    }

    @Test
    @DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
    public void gameOver() throws Exception{
        Map<String,String> map = this.setUpTwoUsers();

        //create and start a game
        this.createAndStartAGame(map.get("ownerToken"), map.get("opponentToken"));

        //set field
        this.mvc.perform(get("/quickgame/3")
                .contentType(MediaType.APPLICATION_JSON_UTF8))
                .andExpect(status().is(200));

        Optional<Game> game = this.gameRepository.findById((long)3);
        Player player1 = game.get().getPlayers().get(0);
        player1.getWorkerList().get(0).move(2,4);
        player1.getWorkerList().get(1).move(3,1);
        Player player2 = game.get().getPlayers().get(1);
        player2.getWorkerList().get(0).move(4,1);
        player2.getWorkerList().get(1).move(0,4);

        //winning conditions
        // 1) move player1's worker and build on position (1,4) --> player 2 cannot move his workers anymore
        this.mvc.perform(put("/games/3/workers")
                .contentType(MediaType.APPLICATION_JSON_UTF8)
                .param("playerId", "1")
                .param("x", "2")
                .param("y", "3")
                .content("{\"id\": \"4\", \"x\": \"2\", \"y\": \"4\"}"))
                .andExpect(status().is(200));

        this.mvc.perform(put("/games/3/buildings")
                .contentType(MediaType.APPLICATION_JSON_UTF8)
                .param("x", "1")
                .param("y", "4")
                .param("playerId", "1")
                .param("buildDome","false"))
                .andExpect(status().is(202));

        // 2) move one of the worker of player 1 on level 3
        this.mvc.perform(put("/games/3/workers")
                .contentType(MediaType.APPLICATION_JSON_UTF8)
                .param("playerId", "1")
                .param("x", "1")
                .param("y", "3")
                .content("{\"id\": \"4\", \"x\": \"2\", \"y\": \"3\"}"))
                .andExpect(status().is(202));
    }

    @Test
    @DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
    public void getAllPossibleMovesAndBuilds() throws Exception{
        Map<String,String> map = this.setUpTwoUsers();

        //create and start a game
        this.createAndStartAGame(map.get("ownerToken"), map.get("opponentToken"));

        //set field
        this.mvc.perform(get("/quickgame/3")
                .contentType(MediaType.APPLICATION_JSON_UTF8))
                .andExpect(status().is(200));

        Optional<Game> game = this.gameRepository.findById((long)3);
        Player player1 = game.get().getPlayers().get(0);
        player1.getWorkerList().get(0).move(2,4);
        player1.getWorkerList().get(1).move(3,1);
        Player player2 = game.get().getPlayers().get(1);
        player2.getWorkerList().get(0).move(4,1);
        player2.getWorkerList().get(1).move(0,4);

        //get all possible moves
        this.mvc.perform(get("/games/3/workers")
                .contentType(MediaType.APPLICATION_JSON_UTF8)
                .param("playerId","1")
                .param("workerId","4"))
                .andExpect(status().is(200));

        //get all possible builds
        this.mvc.perform(get("/games/3/buildings")
                .contentType(MediaType.APPLICATION_JSON_UTF8)
                .param("playerId", "1")
                .param("workerId","4"))
                .andExpect(status().is(200));
    }

    @Test
    @DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
    public void getAllPossibleMovesAndBuildsAtlas() throws Exception{
        Map<String,String> map = this.setUpTwoUsers();

        //create and start a game
        this.createAndStartAGameWithGods(map.get("ownerToken"), map.get("opponentToken"));

        //chooseGod
        //set god for player 1
        this.mvc.perform(put("/games/3/gods")
                .contentType(MediaType.APPLICATION_JSON_UTF8)
                .param("playerId", "1")
                .content("{\"userToken\": \"" + map.get("ownerToken") + "\", \"godName\": \"ATLAS\"}"))
                .andExpect(status().is(200));

        //set god for player 1
        this.mvc.perform(put("/games/3/gods")
                .contentType(MediaType.APPLICATION_JSON_UTF8)
                .param("playerId", "2")
                .content("{\"userToken\": \"" + map.get("opponentToken") + "\", \"godName\": \"ATHENA\"}"))
                .andExpect(status().is(200));

        //set field
        this.mvc.perform(get("/quickgame/3")
                .contentType(MediaType.APPLICATION_JSON_UTF8))
                .andExpect(status().is(200));

        Optional<Game> game = this.gameRepository.findById((long)3);
        Player player1 = game.get().getPlayers().get(0);
        player1.getWorkerList().get(0).move(2,4);
        player1.getWorkerList().get(1).move(3,1);
        Player player2 = game.get().getPlayers().get(1);
        player2.getWorkerList().get(0).move(4,1);
        player2.getWorkerList().get(1).move(0,4);

        //get all possible moves
        this.mvc.perform(get("/games/3/workers")
                .contentType(MediaType.APPLICATION_JSON_UTF8)
                .param("playerId","1")
                .param("workerId","4"))
                .andExpect(status().is(200));

        /*
        this.mvc.perform(put("/games/3/workers")
                .contentType(MediaType.APPLICATION_JSON_UTF8)
                .param("playerId", "1")
                .param("x", "1")
                .param("y", "1")
                .content("{\"id\": \"4\", \"x\": \"0\", \"y\": \"0\"}"))
                .andExpect(status().is(200));
        */

        //get all possible builds
        this.mvc.perform(get("/games/3/buildings")
                .contentType(MediaType.APPLICATION_JSON_UTF8)
                .param("playerId", "1")
                .param("workerId","4"))
                .andExpect(status().is(200));
    }

    @Test
    @DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
    public void getAllPossibleMovesAndBuildsDemeter() throws Exception{
        Map<String,String> map = this.setUpTwoUsers();

        //create and start a game
        this.createAndStartAGameWithGods(map.get("ownerToken"), map.get("opponentToken"));

        //chooseGod
        //set god for player 1
        this.mvc.perform(put("/games/3/gods")
                .contentType(MediaType.APPLICATION_JSON_UTF8)
                .param("playerId", "1")
                .content("{\"userToken\": \"" + map.get("ownerToken") + "\", \"godName\": \"DEMETER\"}"))
                .andExpect(status().is(200));

        //set god for player 1
        this.mvc.perform(put("/games/3/gods")
                .contentType(MediaType.APPLICATION_JSON_UTF8)
                .param("playerId", "2")
                .content("{\"userToken\": \"" + map.get("opponentToken") + "\", \"godName\": \"ATHENA\"}"))
                .andExpect(status().is(200));

        //set field
        this.mvc.perform(get("/quickgame/3")
                .contentType(MediaType.APPLICATION_JSON_UTF8))
                .andExpect(status().is(200));

        Optional<Game> game = this.gameRepository.findById((long)3);
        Player player1 = game.get().getPlayers().get(0);
        player1.getWorkerList().get(0).move(1,0);
        player1.getWorkerList().get(1).move(3,1);
        Player player2 = game.get().getPlayers().get(1);
        player2.getWorkerList().get(0).move(4,1);
        player2.getWorkerList().get(1).move(1,4);

        //get all possible moves
        this.mvc.perform(get("/games/3/workers")
                .contentType(MediaType.APPLICATION_JSON_UTF8)
                .param("playerId","1")
                .param("workerId","4"))
                .andExpect(status().is(200));

        this.mvc.perform(put("/games/3/workers")
                .contentType(MediaType.APPLICATION_JSON_UTF8)
                .param("playerId", "2")
                .param("x", "2")
                .param("y", "3")
                .content("{\"id\": \"7\", \"x\": \"1\", \"y\": \"4\"}"))
                .andExpect(status().is(200));

        //get all possible moves after opponent with god ATHENA moved up
        this.mvc.perform(get("/games/3/workers")
                .contentType(MediaType.APPLICATION_JSON_UTF8)
                .param("playerId","1")
                .param("workerId","4"))
                .andExpect(status().is(200));

        //get all possible builds
        this.mvc.perform(get("/games/3/buildings")
                .contentType(MediaType.APPLICATION_JSON_UTF8)
                .param("playerId", "1")
                .param("workerId","4"))
                .andExpect(status().is(200));

        // perform first build
        this.mvc.perform(put("/games/3/buildings")
                .contentType(MediaType.APPLICATION_JSON_UTF8)
                .param("x", "1")
                .param("y", "1")
                .param("playerId", "1")
                .param("buildDome","false"))
                .andExpect(status().is(200));

        //get all possible builds for optional second build
        this.mvc.perform(get("/games/3/buildings")
                .contentType(MediaType.APPLICATION_JSON_UTF8)
                .param("playerId", "1")
                .param("workerId","4"))
                .andExpect(status().is(200));
    }

    @Test
    @DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
    public void getAllPossibleMovesAndBuildsArtemis() throws Exception{
        Map<String,String> map = this.setUpTwoUsers();

        //create and start a game
        this.createAndStartAGameWithGods(map.get("ownerToken"), map.get("opponentToken"));

        //chooseGod
        //set god for player 1
        this.mvc.perform(put("/games/3/gods")
                .contentType(MediaType.APPLICATION_JSON_UTF8)
                .param("playerId", "1")
                .content("{\"userToken\": \"" + map.get("ownerToken") + "\", \"godName\": \"ARTEMIS\"}"))
                .andExpect(status().is(200));

        //set god for player 2
        this.mvc.perform(put("/games/3/gods")
                .contentType(MediaType.APPLICATION_JSON_UTF8)
                .param("playerId", "2")
                .content("{\"userToken\": \"" + map.get("opponentToken") + "\", \"godName\": \"ATHENA\"}"))
                .andExpect(status().is(200));

        //set field
        this.mvc.perform(get("/quickgame/3")
                .contentType(MediaType.APPLICATION_JSON_UTF8))
                .andExpect(status().is(200));

        Optional<Game> game = this.gameRepository.findById((long)3);
        Player player1 = game.get().getPlayers().get(0);
        player1.getWorkerList().get(0).move(1,0);
        player1.getWorkerList().get(1).move(3,1);
        Player player2 = game.get().getPlayers().get(1);
        player2.getWorkerList().get(0).move(4,1);
        player2.getWorkerList().get(1).move(1,4);

        //get all possible moves
        this.mvc.perform(get("/games/3/workers")
                .contentType(MediaType.APPLICATION_JSON_UTF8)
                .param("playerId","1")
                .param("workerId","4"))
                .andExpect(status().is(200));

        //perform first move
        this.mvc.perform(put("/games/3/workers")
                .contentType(MediaType.APPLICATION_JSON_UTF8)
                .param("playerId", "1")
                .param("x", "1")
                .param("y", "1")
                .content("{\"id\": \"4\", \"x\": \"1\", \"y\": \"0\"}"))
                .andExpect(status().is(200));

        //get all possible moves for optional second move
        this.mvc.perform(get("/games/3/workers")
                .contentType(MediaType.APPLICATION_JSON_UTF8)
                .param("playerId","1")
                .param("workerId","4"))
                .andExpect(status().is(200));

        this.mvc.perform(put("/games/3/workers")
                .contentType(MediaType.APPLICATION_JSON_UTF8)
                .param("playerId", "2")
                .param("x", "2")
                .param("y", "3")
                .content("{\"id\": \"7\", \"x\": \"1\", \"y\": \"4\"}"))
                .andExpect(status().is(200));

        //get all possible moves after opponent with god ATHENA moved up
        this.mvc.perform(get("/games/3/workers")
                .contentType(MediaType.APPLICATION_JSON_UTF8)
                .param("playerId","1")
                .param("workerId","4"))
                .andExpect(status().is(200));

        //get all possible builds
        this.mvc.perform(get("/games/3/buildings")
                .contentType(MediaType.APPLICATION_JSON_UTF8)
                .param("playerId", "1")
                .param("workerId","4"))
                .andExpect(status().is(200));
    }

    @Test
    @DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
    public void getAllPossibleMovesAndBuildsApollo() throws Exception{
        Map<String,String> map = this.setUpTwoUsers();

        //create and start a game
        this.createAndStartAGameWithGods(map.get("ownerToken"), map.get("opponentToken"));

        //chooseGod
        //set god for player 1
        this.mvc.perform(put("/games/3/gods")
                .contentType(MediaType.APPLICATION_JSON_UTF8)
                .param("playerId", "1")
                .content("{\"userToken\": \"" + map.get("ownerToken") + "\", \"godName\": \"APOLLO\"}"))
                .andExpect(status().is(200));

        //set god for player 2
        this.mvc.perform(put("/games/3/gods")
                .contentType(MediaType.APPLICATION_JSON_UTF8)
                .param("playerId", "2")
                .content("{\"userToken\": \"" + map.get("opponentToken") + "\", \"godName\": \"ATHENA\"}"))
                .andExpect(status().is(200));

        //set field
        this.mvc.perform(get("/quickgame/3")
                .contentType(MediaType.APPLICATION_JSON_UTF8))
                .andExpect(status().is(200));

        Optional<Game> game = this.gameRepository.findById((long)3);
        Player player1 = game.get().getPlayers().get(0);
        player1.getWorkerList().get(0).move(1,0);
        player1.getWorkerList().get(1).move(3,1);
        Player player2 = game.get().getPlayers().get(1);
        player2.getWorkerList().get(0).move(1,1);
        player2.getWorkerList().get(1).move(1,4);

        //get all possible moves
        this.mvc.perform(get("/games/3/workers")
                .contentType(MediaType.APPLICATION_JSON_UTF8)
                .param("playerId","1")
                .param("workerId","4"))
                .andExpect(status().is(200));

        //perform first move
        this.mvc.perform(put("/games/3/workers")
                .contentType(MediaType.APPLICATION_JSON_UTF8)
                .param("playerId", "1")
                .param("x", "1")
                .param("y", "1")
                .content("{\"id\": \"4\", \"x\": \"1\", \"y\": \"0\"}"))
                .andExpect(status().is(200));

        //opponent performs move with Godpower ATHENA
        this.mvc.perform(put("/games/3/workers")
                .contentType(MediaType.APPLICATION_JSON_UTF8)
                .param("playerId", "2")
                .param("x", "2")
                .param("y", "3")
                .content("{\"id\": \"7\", \"x\": \"1\", \"y\": \"4\"}"))
                .andExpect(status().is(200));

        //get all possible moves after opponent with god ATHENA moved up
        this.mvc.perform(get("/games/3/workers")
                .contentType(MediaType.APPLICATION_JSON_UTF8)
                .param("playerId","1")
                .param("workerId","4"))
                .andExpect(status().is(200));

        //get all possible builds
        this.mvc.perform(get("/games/3/buildings")
                .contentType(MediaType.APPLICATION_JSON_UTF8)
                .param("playerId", "1")
                .param("workerId","4"))
                .andExpect(status().is(200));
    }

    @Test
    @DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
    public void getAllPossibleMovesAndBuildsAthena() throws Exception{
        Map<String,String> map = this.setUpTwoUsers();

        //create and start a game
        this.createAndStartAGameWithGods(map.get("ownerToken"), map.get("opponentToken"));

        //chooseGod
        //set god for player 1
        this.mvc.perform(put("/games/3/gods")
                .contentType(MediaType.APPLICATION_JSON_UTF8)
                .param("playerId", "1")
                .content("{\"userToken\": \"" + map.get("ownerToken") + "\", \"godName\": \"APOLLO\"}"))
                .andExpect(status().is(200));

        //set god for player 2
        this.mvc.perform(put("/games/3/gods")
                .contentType(MediaType.APPLICATION_JSON_UTF8)
                .param("playerId", "2")
                .content("{\"userToken\": \"" + map.get("opponentToken") + "\", \"godName\": \"ATHENA\"}"))
                .andExpect(status().is(200));

        //set field
        this.mvc.perform(get("/quickgame/3")
                .contentType(MediaType.APPLICATION_JSON_UTF8))
                .andExpect(status().is(200));

        Optional<Game> game = this.gameRepository.findById((long)3);
        Player player1 = game.get().getPlayers().get(0);
        player1.getWorkerList().get(0).move(1,0);
        player1.getWorkerList().get(1).move(3,1);
        Player player2 = game.get().getPlayers().get(1);
        player2.getWorkerList().get(0).move(1,1);
        player2.getWorkerList().get(1).move(1,4);

        //get all possible moves
        this.mvc.perform(get("/games/3/workers")
                .contentType(MediaType.APPLICATION_JSON_UTF8)
                .param("playerId","2")
                .param("workerId","7"))
                .andExpect(status().is(200));

        //get all possible builds
        this.mvc.perform(get("/games/3/buildings")
                .contentType(MediaType.APPLICATION_JSON_UTF8)
                .param("playerId", "2")
                .param("workerId","7"))
                .andExpect(status().is(200));
    }
}


