package ch.uzh.ifi.seal.soprafs19.service;

import ch.uzh.ifi.seal.soprafs19.constant.GameStatus;
import ch.uzh.ifi.seal.soprafs19.entity.Game;
import ch.uzh.ifi.seal.soprafs19.entity.Player;
import ch.uzh.ifi.seal.soprafs19.entity.User;
import ch.uzh.ifi.seal.soprafs19.repository.GameRepository;
import ch.uzh.ifi.seal.soprafs19.repository.PlayerRepository;
import ch.uzh.ifi.seal.soprafs19.repository.UserRepository;
import org.hibernate.annotations.NotFound;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.crossstore.ChangeSetPersister;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

@Service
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

    public List<Long> checkChallenged(Long id, String token){
        System.out.println("#########################debug:");
        System.out.println(token);
        Optional<User> user = userRepository.findById(id);
        System.out.println(user.get().getToken());
        if (user.isEmpty()){
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found with given userId");
        }
        if(!user.get().getToken().equals(token)){
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        }
        return user.get().getChallengers(); //TODO: refactor to return a List of Games
    }

    public void deleteGame(Long GameId, String token) {
        System.out.println("#########################debug:");
        System.out.println(token);
        System.out.println(GameId);
        System.out.println(this.userRepository.findAll());

        if (this.userRepository.findByToken(token).isEmpty()){throw new ResponseStatusException(HttpStatus.UNAUTHORIZED,"user with given token not found");}

        if (this.gameRepository.findById(GameId).isEmpty()){throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Game not found with given ID.");}
        this.playerRepository.deleteAll(this.gameRepository.findById(GameId).get().getPlayers());  // TODO-Note: if Game is deleted Player get deleted too.
        this.gameRepository.findById(GameId).get().setStatus(GameStatus.DELETED);
    }

    public void authenticate(Long id, String token){
        Optional<Player> player = this.playerRepository.findById(id);
        if (player.isEmpty()){throw new ResponseStatusException(HttpStatus.NOT_FOUND, "user with given id not found!");}

        if(!player.get().getToken().equals(token)){throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "User is not authorized.FindById doesn't match token.");}
    }


}
