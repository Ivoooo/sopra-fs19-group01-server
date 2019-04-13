package ch.uzh.ifi.seal.soprafs19.service;

import ch.uzh.ifi.seal.soprafs19.Application;
import ch.uzh.ifi.seal.soprafs19.controller.UserController;
import ch.uzh.ifi.seal.soprafs19.entity.User;
import ch.uzh.ifi.seal.soprafs19.repository.UserRepository;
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

import static org.hamcrest.core.IsNull.notNullValue;
import static org.hamcrest.core.IsEqual.equalTo;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Test class for the UserResource REST resource.
 *
 * @see UserService
 */
@RunWith(SpringRunner.class)
@SpringBootTest(classes= Application.class)
@AutoConfigureMockMvc
@Transactional
public class UserControllerTest {

    @Autowired
    private MockMvc mvc;

    @Test
    @Ignore
    @DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
    public void fetchUsers() throws Exception {

        //get no users
        this.mvc.perform(get("/users"))
                .andExpect(status().is(200));

        //create a user
        this.mvc.perform(post("/users")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"username\": \"testUser\", \"password\": \"testPassword\"}"));

        //get one user
        this.mvc.perform(get("/users"))
                .andExpect(status().is(200));




    }

    @Test
    @Ignore
    @DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
    public void getUser() throws Exception {

        //create a user
        this.mvc.perform(post("/users")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"username\": \"testUser\", \"password\": \"testPassword\"}"));

        //get valid user
        this.mvc.perform(get("/users/1"))
                .andExpect(status().is(200))
                .andExpect(jsonPath("$._links", notNullValue()))
                .andExpect(jsonPath("$.username", equalTo("testUser")));

        //get invalid user
        this.mvc.perform(get("/users/0"))
                .andExpect(status().is(404));
    }

    @Test
    @Ignore
    @DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
    public void createUser() throws Exception {

        //create a user
        this.mvc.perform(post("/users")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"username\": \"testUser\", \"password\": \"testPassword\"}"))
                .andExpect(status().is(201)) //andDo(print()).
                .andExpect(jsonPath("$._links", notNullValue()))
                .andExpect(jsonPath("$.username", equalTo("testUser")));

        //create an already existing user
        this.mvc.perform(post("/users")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"username\": \"testUser\", \"password\": \"test11Password\"}"))
                .andExpect(status().is(409));

        //create an already existing user + password
        this.mvc.perform(post("/users")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"username\": \"testUser\", \"password\": \"testPassword\"}"))
                .andExpect(status().is(409));
    }

    @Test
    @Ignore
    @DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
    public void changeOnlineStatus() throws Exception {

        //create user
        this.mvc.perform(post("/users")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"username\": \"testUser\", \"password\": \"testPassword\"}"))
                .andExpect(status().is(201)) //andDo(print()).
                .andExpect(jsonPath("$._links", notNullValue()))
                .andExpect(jsonPath("$.username", equalTo("testUser")))
                .andExpect(jsonPath("$.status", equalTo("ONLINE")));

        //log off
        this.mvc.perform(post("/login/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(""))
                .andExpect(status().is(202))
                .andExpect(jsonPath("$.status", equalTo("OFFLINE")));

        //proper login
        this.mvc.perform(post("/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"username\": \"testUser\", \"password\": \"testPassword\"}"))
                .andExpect(status().is(202))
                .andExpect(jsonPath("$.token", notNullValue()))
                .andExpect(jsonPath("$.status", equalTo("ONLINE")));

        //wrong password
        this.mvc.perform(post("/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"username\": \"testUser\", \"password\": \"wrongPassword\"}"))
                .andExpect(status().is(400));

        //username doesn't exist
        this.mvc.perform(post("/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"username\": \"testWrongUser\", \"password\": \"testPassword\"}"))
                .andExpect(status().is(404));
    }

    @Test
    @Ignore
    @DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
    public void updateUser() throws Exception {

        //create user
        this.mvc.perform(post("/users")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"username\": \"testUser\", \"password\": \"testPassword\"}"))
                .andExpect(status().is(201)) //andDo(print()).
                .andExpect(jsonPath("$._links", notNullValue()))
                .andExpect(jsonPath("$.username", equalTo("testUser")))
                .andExpect(jsonPath("$.status", equalTo("ONLINE")));

        this.mvc.perform(post("/users")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"username\": \"testUser1\", \"password\": \"testPassword\"}"))
                .andExpect(status().is(201)) //andDo(print()).
                .andExpect(jsonPath("$._links", notNullValue()))
                .andExpect(jsonPath("$.username", equalTo("testUser1")))
                .andExpect(jsonPath("$.status", equalTo("ONLINE")));

        //get user
        MvcResult result =
        this.mvc.perform(get("/users/1"))
                .andExpect(status().is(200))
                .andExpect(jsonPath("$._links", notNullValue()))
                .andExpect(jsonPath("$.username", equalTo("testUser")))
                .andReturn();

        String jsonAsString = result.getResponse().getContentAsString();

        JSONObject jsonObj = new JSONObject(jsonAsString);
        String token = jsonObj.getString("token");


        //update birthday + username
        String putBody = "{\"name\": \"testName\",\"username\": \"testUserUpdated\", \"birthdayDate\": " +
                "\"1993-02-06\", \"token\": \"" + token + "\"}";

        this.mvc.perform(put("/users/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(putBody))
                .andExpect(status().is(204))
                .andExpect(jsonPath("$.name", equalTo("testName")))
                .andExpect(jsonPath("$.username", equalTo("testUserUpdated")))
                .andExpect(jsonPath("$.birthdayDate", equalTo("1993-02-06")));

        //update user doesn't exist
        this.mvc.perform(put("/users/0")
                .contentType(MediaType.APPLICATION_JSON)
                .content(putBody))
                .andExpect(status().is(404));

        //update user to already taken username
        putBody = "{\"name\": \"testName\",\"username\": \"testUser1\", \"birthdayDate\": " +
                "\"1973-02-06\", \"token\": \"" + token + "\"}";
        this.mvc.perform(put("/users/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(putBody))
                .andExpect(status().is(409));

        //update only birthday
        putBody = "{\"name\": \"testName\",\"username\": null, \"birthdayDate\": " +
                "\"1991-02-06\", \"token\": \"" + token + "\"}";

        this.mvc.perform(put("/users/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(putBody))
                .andExpect(status().is(204))
                .andExpect(jsonPath("$.name", equalTo("testName")))
                .andExpect(jsonPath("$.username", equalTo("testUserUpdated")))
                .andExpect(jsonPath("$.birthdayDate", equalTo("1991-02-06")));
    }

    @Test
    @Ignore
    @DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
    public void deleteUser() throws Exception {

        //create a user
        this.mvc.perform(post("/users")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"username\": \"testUser\", \"password\": \"testPassword\"}"));

        //get user
        MvcResult result =
                this.mvc.perform(get("/users/1"))
                        .andExpect(status().is(200))
                        .andExpect(jsonPath("$._links", notNullValue()))
                        .andExpect(jsonPath("$.username", equalTo("testUser")))
                        .andReturn();

        String jsonAsString = result.getResponse().getContentAsString();

        JSONObject jsonObj = new JSONObject(jsonAsString);
        String token = jsonObj.getString("token");

        //delete user
        this.mvc.perform(put("/users/1/delete")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"username\": \"testUser\", \"token\":" + token + "}"))
                .andExpect(status().is(201));

        //delete non-existing user
        this.mvc.perform(put("/users/0/delete")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"username\": \"testUser\", \"token\":" + token + "}"))
                .andExpect(status().is(401));
    }

    @Test
    @Ignore
    @DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
    public void loginUser() throws Exception {

        //create a user
        this.mvc.perform(post("/users")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"username\": \"testUser\", \"password\": \"testPassword\"}"));

        //login successfully
        this.mvc.perform(post("/users")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"username\": \"testUser\", \"password\": \"testPassword\"}"))
                .andExpect(jsonPath("$._links", notNullValue()))
                .andExpect(jsonPath("$.username", equalTo("testUser")))
                .andExpect(status().is(201));

        //fail to login
        this.mvc.perform(put("/users/1/delete")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"username\": \"testUser\", \"password\": \"wrongPassword\"}"))
                .andExpect(status().is(401));
    }

    @Test
    @Ignore
    @DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
    public void logoutUser() throws Exception {

        //create a user
        this.mvc.perform(post("/users")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"username\": \"testUser\", \"password\": \"testPassword\"}"));

        //login successfully
        this.mvc.perform(post("/users")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"username\": \"testUser\", \"password\": \"testPassword\"}"))
                .andExpect(status().is(201));

        //logout
        this.mvc.perform(put("/users/1/delete")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"username\": \"testUser\", \"password\": \"testPassword\"}"))
                .andExpect(status().is(201));
    }


    //SHOULD BE MOVED TO GamesController eventually but kept here for assignment 2
    @Test
    @Ignore
    @DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
    public void getGames() throws Exception {

        //get no games
        this.mvc.perform(get("/games"))
                .andExpect(status().is(200));
    }

    @Test
    @Ignore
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

        JSONObject jsonObj = new JSONObject(jsonAsString);
        String token = jsonObj.getString("token");

        //create game
        this.mvc.perform(post("/games")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"userId\": \"1\", \"token\": \"" + token + "\", \"OpponentId\": \"2\"}"))
                .andExpect(status().is(200));

        //create a game with non-existent opponent
        this.mvc.perform(post("/games")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"userId\": \"1\", \"token\": \"" + token + "\", \"OpponentId\": \"0\"}"))
                .andExpect(status().is(200));

        //wrong credentials
        this.mvc.perform(post("/games")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"userId\": \"0\", \"token\": \"" + token + "\", \"OpponentId\": \"2\"}"))
                .andExpect(status().is(400));

        this.mvc.perform(post("/games")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"userId\": \"1\", \"token\": \"" + "wrongToken" + "\", \"OpponentId\": \"2\"}"))
                .andExpect(status().is(400));
    }

}
