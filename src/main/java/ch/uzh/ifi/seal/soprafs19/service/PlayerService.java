package ch.uzh.ifi.seal.soprafs19.service;

import ch.uzh.ifi.seal.soprafs19.entity.Player;
import ch.uzh.ifi.seal.soprafs19.entity.User;
import ch.uzh.ifi.seal.soprafs19.repository.GameRepository;
import ch.uzh.ifi.seal.soprafs19.repository.PlayerRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class PlayerService {

    private final PlayerRepository playerRepository;

    @Autowired
    protected PlayerService(PlayerRepository playerRepository){
        this.playerRepository = playerRepository;
    }
    public Player createPlayer(User user){
        Player player = new Player();
        player.setToken(user.getToken());
        user.setPlayer(player);
        playerRepository.save(player);
        return player;
    }
}
