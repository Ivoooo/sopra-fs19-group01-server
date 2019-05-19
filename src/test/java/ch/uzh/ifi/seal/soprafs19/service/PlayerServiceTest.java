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
    public void createPlayerTest(){
        User user1 = this.userService.createUser(setupTestUser1());
        //player does not exist
        Optional<Player> notExistingPlayer = this.playerRepository.findById(user1.getId());
        Assert.assertEquals(Optional.empty(),notExistingPlayer);

        // set up player
        this.playerService.createPlayer(user1);
        Assert.assertTrue(this.playerRepository.findById(user1.getId()).isPresent());
    }

    @Test
    @DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
    public void deletePlayerTest(){
        // set up player
        User user1 = this.userService.createUser(setupTestUser1());
        this.playerService.createPlayer(user1);

        //delete Player
        this.playerService.deletePlayer(user1.getId());
        Assert.assertFalse(this.playerRepository.findById(user1.getId()).isPresent());
    }

    @Test
    @DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
    public void initiateWorkerTest(){
        User user1 = this.userService.createUser(setupTestUser1());

        // set up player
        this.playerService.createPlayer(user1);
        Optional<Player> player1 = this.playerRepository.findById(user1.getId());
        Assert.assertTrue(player1.get().getWorkerList().isEmpty());

        //initiate workers
        this.playerService.initiateWorkers(player1.get().getId());
        player1 = this.playerRepository.findById(player1.get().getId());
        Assert.assertFalse(player1.get().getWorkerList().isEmpty());
    }

    @Test
    @DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
    public void createGodAndSetTest(){
        User user1 = this.userService.createUser(setupTestUser1());

        // set up player
        this.playerService.createPlayer(user1);
        Optional<Player> player1 = this.playerRepository.findById(user1.getId());
        Assert.assertNull(player1.get().getGod());

        //initiate basic god
        this.playerService.createGodAndSet(player1.get().getId());
        player1 = this.playerRepository.findById(user1.getId());
        Assert.assertEquals("BASICGOD", player1.get().getGod().getName());
    }

    @Test
    @DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
    public void createSpecialGodAndSetTestAtlas(){
        User user1 = this.userService.createUser(setupTestUser1());

        // set up player
        this.playerService.createPlayer(user1);
        Optional<Player> player1 = this.playerRepository.findById(user1.getId());
        Assert.assertNull(player1.get().getGod());

        //initiate special god
        this.playerService.createSpecialGodAndSet(player1.get().getId(),"ATLAS");
        player1 = this.playerRepository.findById(user1.getId());
        Assert.assertEquals("ATLAS", player1.get().getGod().getName());
    }

    @Test
    @DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
    public void createSpecialGodAndSetTestApollo(){
        User user1 = this.userService.createUser(setupTestUser1());

        // set up player
        this.playerService.createPlayer(user1);
        Optional<Player> player1 = this.playerRepository.findById(user1.getId());
        Assert.assertNull(player1.get().getGod());

        //initiate special god
        this.playerService.createSpecialGodAndSet(player1.get().getId(),"APOLLO");
        player1 = this.playerRepository.findById(user1.getId());
        Assert.assertEquals("APOLLO", player1.get().getGod().getName());
    }

    @Test
    @DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
    public void createSpecialGodAndSetTestArtemis(){
        User user1 = this.userService.createUser(setupTestUser1());

        // set up player
        this.playerService.createPlayer(user1);
        Optional<Player> player1 = this.playerRepository.findById(user1.getId());
        Assert.assertNull(player1.get().getGod());

        //initiate special god
        this.playerService.createSpecialGodAndSet(player1.get().getId(),"ARTEMIS");
        player1 = this.playerRepository.findById(user1.getId());
        Assert.assertEquals("ARTEMIS", player1.get().getGod().getName());
    }

    @Test
    @DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
    public void createSpecialGodAndSetTestAthena(){
        User user1 = this.userService.createUser(setupTestUser1());

        // set up player
        this.playerService.createPlayer(user1);
        Optional<Player> player1 = this.playerRepository.findById(user1.getId());
        Assert.assertNull(player1.get().getGod());

        //initiate special god
        this.playerService.createSpecialGodAndSet(player1.get().getId(),"ATHENA");
        player1 = this.playerRepository.findById(user1.getId());
        Assert.assertEquals("ATHENA", player1.get().getGod().getName());
    }

    @Test
    @DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
    public void createSpecialGodAndSetTestDemeter(){
        User user1 = this.userService.createUser(setupTestUser1());

        // set up player
        this.playerService.createPlayer(user1);
        Optional<Player> player1 = this.playerRepository.findById(user1.getId());
        Assert.assertNull(player1.get().getGod());

        //initiate special god
        this.playerService.createSpecialGodAndSet(player1.get().getId(),"DEMETER");
        player1 = this.playerRepository.findById(user1.getId());
        Assert.assertEquals("DEMETER", player1.get().getGod().getName());
    }

    @Test
    @DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
    public void createSpecialGodAndSetTestHephaestus(){
        User user1 = this.userService.createUser(setupTestUser1());

        // set up player
        this.playerService.createPlayer(user1);
        Optional<Player> player1 = this.playerRepository.findById(user1.getId());
        Assert.assertNull(player1.get().getGod());

        //initiate special god
        this.playerService.createSpecialGodAndSet(player1.get().getId(),"HEPHAESTUS");
        player1 = this.playerRepository.findById(user1.getId());
        Assert.assertEquals("HEPHAESTUS", player1.get().getGod().getName());
    }

    @Test
    @DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
    public void createSpecialGodAndSetTestHermes(){
        User user1 = this.userService.createUser(setupTestUser1());

        // set up player
        this.playerService.createPlayer(user1);
        Optional<Player> player1 = this.playerRepository.findById(user1.getId());
        Assert.assertNull(player1.get().getGod());

        //initiate special god
        this.playerService.createSpecialGodAndSet(player1.get().getId(),"HERMES");
        player1 = this.playerRepository.findById(user1.getId());
        Assert.assertEquals("HERMES", player1.get().getGod().getName());
    }

    @Test
    @DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
    public void createSpecialGodAndSetTestPan(){
        User user1 = this.userService.createUser(setupTestUser1());

        // set up player
        this.playerService.createPlayer(user1);
        Optional<Player> player1 = this.playerRepository.findById(user1.getId());
        Assert.assertNull(player1.get().getGod());

        //initiate special god
        this.playerService.createSpecialGodAndSet(player1.get().getId(),"PAN");
        player1 = this.playerRepository.findById(user1.getId());
        Assert.assertEquals("PAN", player1.get().getGod().getName());
    }

    @Test
    @DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
    public void createSpecialGodAndSetTestMinotaur(){
        User user1 = this.userService.createUser(setupTestUser1());

        // set up player
        this.playerService.createPlayer(user1);
        Optional<Player> player1 = this.playerRepository.findById(user1.getId());
        Assert.assertNull(player1.get().getGod());

        //initiate special god
        this.playerService.createSpecialGodAndSet(player1.get().getId(),"MINOTAUR");
        player1 = this.playerRepository.findById(user1.getId());
        Assert.assertEquals("MINOTAUR", player1.get().getGod().getName());
    }

    @Test
    @DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
    public void createSpecialGodAndSetTestPrometheus(){
        User user1 = this.userService.createUser(setupTestUser1());

        // set up player
        this.playerService.createPlayer(user1);
        Optional<Player> player1 = this.playerRepository.findById(user1.getId());
        Assert.assertNull(player1.get().getGod());

        //initiate special god
        this.playerService.createSpecialGodAndSet(player1.get().getId(),"PROMETHEUS");
        player1 = this.playerRepository.findById(user1.getId());
        Assert.assertEquals("PROMETHEUS", player1.get().getGod().getName());
    }
}
