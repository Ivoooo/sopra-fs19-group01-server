package ch.uzh.ifi.seal.soprafs19.controller;


import ch.uzh.ifi.seal.soprafs19.Application;
import ch.uzh.ifi.seal.soprafs19.constant.GameStatus;
import ch.uzh.ifi.seal.soprafs19.constant.UserStatus;
import ch.uzh.ifi.seal.soprafs19.controller.UserController;
import ch.uzh.ifi.seal.soprafs19.entity.User;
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

        //set god for player 1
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
}


