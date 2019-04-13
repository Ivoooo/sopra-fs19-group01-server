package ch.uzh.ifi.seal.soprafs19.service;

import ch.uzh.ifi.seal.soprafs19.constant.GameStatus;
import ch.uzh.ifi.seal.soprafs19.entity.Game;
import ch.uzh.ifi.seal.soprafs19.entity.Player;
import ch.uzh.ifi.seal.soprafs19.entity.User;
import ch.uzh.ifi.seal.soprafs19.repository.GameRepository;
import ch.uzh.ifi.seal.soprafs19.repository.PlayerRepository;
import org.hibernate.annotations.NotFound;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.crossstore.ChangeSetPersister;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class GameService {

    private final GameRepository gameRepository;
    private final PlayerRepository playerRepository;

    @Autowired
    protected GameService(GameRepository gameRepository, PlayerRepository playerRepository){
        this.gameRepository = gameRepository;
        this.playerRepository = playerRepository;
    }


    public Game createGame(String GameName, User GameOwner, List<Player> players, GameStatus status) {
        return new Game(GameName, GameOwner, players, status);
    }

    public Iterable<Game> getAllGames(){
        return this.gameRepository.findAll();
    }

    public Game getGameById(long id) {return this.gameRepository.findById(id);}

    public void deleteGame(Long GameId) {
        Game game = this.gameRepository.findById(GameId).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Game not found with given ID.")); //TODO: muss in API geändert werden zu 404 nicht 402!
        this.playerRepository.deleteAll(game.getPlayers());  // TODO: Note, if Game is deleted Player get deleted too.
        game.setStatus(GameStatus.DELETED);
        this.gameRepository.save(game);
    }

    public void addToPlayers(Player playerToAdd){

    }


}
