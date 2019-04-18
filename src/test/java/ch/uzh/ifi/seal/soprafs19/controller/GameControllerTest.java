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

    public User setupTestUser(){
        User testUser = new User();
        testUser.setName("testName");
        testUser.setUsername("testUsername");
        testUser.setPassword("testPassword");
        testUser.setToken("g");
        testUser.setStatus(UserStatus.ONLINE);
        return testUser;
    }

    public User setupOtherTestUser(){
        User testUser = new User();
        testUser.setName("OthertestName");
        testUser.setUsername("OthertestUsername");
        testUser.setPassword("OthertestPassword");
        testUser.setToken("a");
        testUser.setStatus(UserStatus.ONLINE);
        return testUser;
    }

    @Test
    @DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
    public void checkChallenged() throws Exception {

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

        //create game
        this.mvc.perform(post("/games/")
                .contentType(MediaType.APPLICATION_JSON_UTF8)
                .param("userId", "1")
                .content("{\"ownerToken\": \"" + ownerToken + "\", \"opponentToken\": \"" + opponentToken + "\", \"gameType\": \"BASIC\"}"))
                .andExpect(status().is(201));

        this.mvc.perform(get("/users/2/games/?token="+opponentToken))
                //.content("{\"userToken\": \""+userToken+"\"}")
                .andExpect(status().is(200));

    }

    @Test //TODO: update test after endpoint is created
    @Ignore
    @DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
    public void getGames() throws Exception {
        //get no games
        this.mvc.perform(get("/games"))
                .andExpect(status().is(200));
    }

    @Test
    @DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
    public void addGame() throws Exception {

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

        //create game
        this.mvc.perform(post("/games/")
                .contentType(MediaType.APPLICATION_JSON_UTF8)
                .param("userId", "1")
                .content("{\"ownerToken\": \"" + ownerToken + "\", \"opponentToken\": \"" + opponentToken + "\", \"gameType\": \"BASIC\"}"))
                .andExpect(status().is(201));

        String notExistingToken = "98b440ef-8482-14ca-aaf8-ae81a92bb44a";
        //create a game with non-existent opponent
        this.mvc.perform(post("/games")
                .contentType(MediaType.APPLICATION_JSON)
                .param("userId", "1")
                .content("{ \"ownerToken\": \"" + ownerToken + "\", \"opponentToken\": \"" + notExistingToken + "\", \"gameType\": \"BASIC\"}"))
                .andExpect(status().is(404));
        //wrong credentials
        this.mvc.perform(post("/games")
                .contentType(MediaType.APPLICATION_JSON)
                .param("userId", "0")
                .content("{\"userId\": \"0\", \"ownerToken\": \"" + ownerToken + "\", \"opponentToken\": \"" + opponentToken +"\", \"gameType\": \"BASIC\"}"))
                .andExpect(status().is(404));

        String wrongToken2 = opponentToken;
        this.mvc.perform(post("/games")
                .contentType(MediaType.APPLICATION_JSON)
                .param("userId", "1")
                .content("{\"ownerToken\": \"" + wrongToken2+ "\", \"opponentToken\": \"" +opponentToken+"\", \"gameType\": \"BASIC\"}"))
                .andExpect(status().is(401));
    }

    @Test
    @DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
    public void startGame() throws Exception{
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

        //create game
        this.mvc.perform(post("/games/")
                .contentType(MediaType.APPLICATION_JSON_UTF8)
                .param("userId", "1")
                .content("{\"ownerToken\": \"" + ownerToken + "\", \"opponentToken\": \"" + opponentToken + "\", \"gameType\": \"BASIC\"}"))
                .andExpect(status().is(201));

        //accept challenge and start the game
        this.mvc.perform(put("/games/3/challenges/1/2")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"opponentToken\": \"" + opponentToken + "\"}"))
                .andExpect(status().is(202));
    }

    @Test
    @DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
    public void deleteGame() throws Exception{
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

        //create game
        this.mvc.perform(post("/games/")
                .contentType(MediaType.APPLICATION_JSON_UTF8)
                .param("userId", "1")
                .content("{\"ownerToken\": \"" + ownerToken + "\", \"opponentToken\": \"" + opponentToken + "\", \"gameType\": \"BASIC\"}"))
                .andExpect(status().is(201));

        // decline challenge
        this.mvc.perform(delete("/games/3/challenges/1/2")
                .contentType(MediaType.APPLICATION_JSON_UTF8)
                .content("{\"ownerToken\": \"" + ownerToken + "\", \"userToken\": \"" + opponentToken + "\"}"))
                .andExpect(status().is(202));
    }

    @Test
    @DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
    public void setWorkers() throws Exception{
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

        //Create game
        this.mvc.perform(post("/games/")
                .contentType(MediaType.APPLICATION_JSON_UTF8)
                .param("userId", "1")
                .content("{\"ownerToken\": \"" + ownerToken + "\", \"opponentToken\": \"" + opponentToken + "\", \"gameType\": \"BASIC\"}"))
                .andExpect(status().is(201));

        //accept challenge and start the game
        this.mvc.perform(put("/games/3/challenges/1/2")
                .contentType(MediaType.APPLICATION_JSON_UTF8)
                .content("{\"opponentToken\": \"" + opponentToken + "\"}"))
                .andExpect(status().is(202));

        //set god for player 1
        this.mvc.perform(put("/games/3/gods")
                .contentType(MediaType.APPLICATION_JSON_UTF8)
                .param("playerId", "1")
                .content("{\"userToken\": \"" + ownerToken + "\", \"god\": \"BASIC\"}"))
        .andExpect(status().is(200));

        //set god for player 1
        this.mvc.perform(put("/games/3/gods")
                .contentType(MediaType.APPLICATION_JSON_UTF8)
                .param("playerId", "2")
                .content("{\"userToken\": \"" + opponentToken + "\", \"god\": \"BASIC\"}"))
                .andExpect(status().is(200));
    }
}


