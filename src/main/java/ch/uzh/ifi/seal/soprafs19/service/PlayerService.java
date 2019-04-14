package ch.uzh.ifi.seal.soprafs19.service;

import ch.uzh.ifi.seal.soprafs19.entity.Player;
import ch.uzh.ifi.seal.soprafs19.entity.User;
import ch.uzh.ifi.seal.soprafs19.repository.PlayerRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import javax.transaction.Transactional;
import java.util.Optional;


@Service
@Transactional
public class PlayerService {

    private final PlayerRepository playerRepository;

    @Autowired
    public PlayerService(PlayerRepository playerRepository){
        this.playerRepository = playerRepository;
    }

    public Player createPlayer(User user){ // TODO: could be set to void
        Player player = new Player();
        player.setToken(user.getToken());
        player.setId(user.getId());
        user.setPlayer(user.getId());
        this.playerRepository.save(player);
        return player;
    }

    public Optional<Player> getPlayerById(Long id){
        return this.playerRepository.findById(id);
    }

    public Optional<Player> getPlayerByToken(String token){
        return this.playerRepository.findByToken(token);
    }

    public void setGod(String playerToken, String hero){

    }

    public void savePlayer(Player player){
        this.playerRepository.save(player);
    }

}
