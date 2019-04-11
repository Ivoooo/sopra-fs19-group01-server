package ch.uzh.ifi.seal.soprafs19.service;

import ch.uzh.ifi.seal.soprafs19.entity.Player;
import ch.uzh.ifi.seal.soprafs19.entity.User;

public class PlayerService {


    private void createPlayer(User user){
        Player player = new Player();
        player.setToken(player.getToken());
        user.setPlayer(player);
    }
}
