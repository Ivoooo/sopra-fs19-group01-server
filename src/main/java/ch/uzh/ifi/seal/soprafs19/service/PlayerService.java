package ch.uzh.ifi.seal.soprafs19.service;

import ch.uzh.ifi.seal.soprafs19.entity.Player;
import ch.uzh.ifi.seal.soprafs19.entity.User;
import ch.uzh.ifi.seal.soprafs19.entity.Worker;
import ch.uzh.ifi.seal.soprafs19.repository.PlayerRepository;
import ch.uzh.ifi.seal.soprafs19.repository.WorkerRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import javax.transaction.Transactional;
import java.util.ArrayList;
import java.util.Optional;


@Service
@Transactional
public class PlayerService {

    private final PlayerRepository playerRepository;
    private final WorkerRepository workerRepository;

    @Autowired
    public PlayerService(PlayerRepository playerRepository, WorkerRepository workerRepository){
        this.playerRepository = playerRepository;
        this.workerRepository = workerRepository;
    }

    public Player createPlayer(User user){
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
        this.workerRepository.saveAll(player.getWorkerList());
    }

    public void initiateWorkers(Player player){
        Worker worker1 = new Worker();
        Worker worker2 = new Worker();
        workerRepository.save(worker1);workerRepository.save(worker2);
        player.setWorkerList(new ArrayList<Worker>(){{add(worker1); add(worker2);}});
        player.setSelectedWorker(worker1); // TODO: randomly choosing worker1 for testing reasons
        playerRepository.save(player);
    }

}
