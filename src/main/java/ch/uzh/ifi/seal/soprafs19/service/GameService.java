package ch.uzh.ifi.seal.soprafs19.service;

import ch.uzh.ifi.seal.soprafs19.constant.GameStatus;
import ch.uzh.ifi.seal.soprafs19.entity.Game;
import ch.uzh.ifi.seal.soprafs19.entity.Player;
import ch.uzh.ifi.seal.soprafs19.entity.User;
import ch.uzh.ifi.seal.soprafs19.entity.Field;
import ch.uzh.ifi.seal.soprafs19.repository.GameRepository;
import ch.uzh.ifi.seal.soprafs19.repository.PlayerRepository;
import ch.uzh.ifi.seal.soprafs19.repository.UserRepository;
import org.hibernate.annotations.NotFound;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.crossstore.ChangeSetPersister;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import javax.transaction.Transactional;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class GameService {

    private final GameRepository gameRepository;
    private final PlayerRepository playerRepository;
    private final UserRepository userRepository;

    @Autowired
    protected GameService(GameRepository gameRepository, PlayerRepository playerRepository, UserRepository userRepository){
        this.gameRepository = gameRepository;
        this.playerRepository = playerRepository;
        this.userRepository = userRepository;
    }

    public Game createGame(String GameOwnerToken,  GameStatus status) {
        Game newGame = new Game();
        newGame.setOwner(GameOwnerToken);
        newGame.setStatus(status);
        gameRepository.save(newGame);
        return newGame;
    }

    public void deleteGame(Long GameId, String token) {
        Optional<Game> game = this.gameRepository.findById(GameId);

        if (this.userRepository.findByToken(token).isEmpty()){throw new ResponseStatusException(HttpStatus.UNAUTHORIZED,"user with given token not found");}

        if (game.isEmpty()){throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Game not found with given ID.");}
        this.playerRepository.deleteAll(game.get().getPlayers());  // TODO-Note: if Game is deleted Player get deleted too.
        game.get().setStatus(GameStatus.DELETED);
        this.gameRepository.save(game.get());
    }

    public void authenticate(Long id, String token){
        Optional<User> user = this.userRepository.findById(id);
        if (user.isEmpty()){throw new ResponseStatusException(HttpStatus.NOT_FOUND, "user with given id not found!");}

        if(!user.get().getToken().equals(token)){throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "User is not authorized.FindById doesn't match token.");}
    }

    public Field createField(){
        return new Field();
    }

}
