package ch.uzh.ifi.seal.soprafs19.service;

import ch.uzh.ifi.seal.soprafs19.constant.GameStatus;
import ch.uzh.ifi.seal.soprafs19.entity.Game;
import ch.uzh.ifi.seal.soprafs19.entity.Player;
import ch.uzh.ifi.seal.soprafs19.entity.User;
import ch.uzh.ifi.seal.soprafs19.entity.Field;
import ch.uzh.ifi.seal.soprafs19.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import javax.transaction.Transactional;
import java.util.Optional;

@Service
@Transactional
public class GameService {

    private final GameRepository gameRepository;
    private final PlayerRepository playerRepository;
    private final UserRepository userRepository;
    private final FieldRepository fieldRepository;
    private final WorkerRepository workerRepository;

    @Autowired
    protected GameService(GameRepository gameRepository, PlayerRepository playerRepository, UserRepository userRepository, FieldRepository fieldRepository, WorkerRepository workerRepository){
        this.gameRepository = gameRepository;
        this.playerRepository = playerRepository;
        this.userRepository = userRepository;
        this.fieldRepository = fieldRepository;
        this.workerRepository = workerRepository;
    }

    public Game createGame(String GameOwnerToken,  GameStatus status) {
        Game newGame = new Game();
        newGame.setOwner(GameOwnerToken);
        newGame.setStatus(status);
        gameRepository.save(newGame);
        return newGame;
    }

    public void deleteGameChallenge(Long GameId) {
        Optional<Game> game = this.gameRepository.findById(GameId);
        System.out.println("########## Stage 1");

        //if (this.userRepository.findByToken(token).isEmpty()){throw new ResponseStatusException(HttpStatus.UNAUTHORIZED,"user with given token not found");}
        System.out.println("########## Stage 2");
        if (game.isEmpty()){throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Game with given ID not found.");}
        System.out.println("########## Stage 3");
        //TODO: you have to accept first in order to create players. Here we decline the challenge request, so we don't have any players yet
        //this.playerRepository.deleteAll(game.get().getPlayers());  // TODO-Note: if Game is deleted Player get deleted too.
        game.get().setStatus(GameStatus.DELETED);
        System.out.println("########## Stage 4");
        this.gameRepository.save(game.get());
        System.out.println("########## Stage 5");
    }

    public void authenticate(Long id, String token){
        Optional<User> user = this.userRepository.findById(id);
        if (user.isEmpty()){throw new ResponseStatusException(HttpStatus.NOT_FOUND, "user with given id not found!");}

        if(!user.get().getToken().equals(token)){throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "User is not authorized.FindById doesn't match token.");}
    }

    public void abandonGame(Long gameId){
        Game game = this.gameRepository.findById(gameId).get();
        game.setStatus(GameStatus.DELETED);

        Player player1 = this.playerRepository.findById(game.getPlayerIds().get(0)).get();
        Player player2 = this.playerRepository.findById(game.getPlayerIds().get(1)).get();

        this.playerRepository.delete(player1);
        this.playerRepository.delete(player2);
        this.gameRepository.save(game);
    }

    public void createField(Long gameId){ // TODO: could be set to void
        Field field = new Field();
        System.out.println("####### GameService 1: Field object created.");

        this.fieldRepository.save(field);
        System.out.println("####### GameService 2: Field saved in repo.");

        Game game = this.gameRepository.findById(gameId).get();
        System.out.println("####### GameService 3: got game from gameRepo.");
        System.out.println("####### GameService game.fieldId: "+ game.getFieldId());

        game.setFieldId(field.getId());
        System.out.println("####### GameService 4: set fieldId in game object.");


        this.gameRepository.save(game);
        System.out.println("####### GameService 5: save game.");
        System.out.println("####### GameService field.getId(): "+ field.getId());
        System.out.println("####### GameService game.fieldId: "+ game.getFieldId());
    }

    public Player findPlayerByToken(String token){
        return this.playerRepository.findByToken(token).get();
    }
}