package ch.uzh.ifi.seal.soprafs19.service;
import ch.uzh.ifi.seal.soprafs19.entity.*;
import ch.uzh.ifi.seal.soprafs19.repository.GodRepository;
import ch.uzh.ifi.seal.soprafs19.repository.PlayerRepository;
import ch.uzh.ifi.seal.soprafs19.repository.WorkerRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import javax.transaction.Transactional;
import java.util.Optional;


@Service
@Transactional
public class PlayerService {

    private final PlayerRepository playerRepository;
    private final WorkerRepository workerRepository;
    private final GodRepository godRepository;

    @Autowired
    public PlayerService(PlayerRepository playerRepository, WorkerRepository workerRepository, GodRepository godRepository){
        this.playerRepository = playerRepository;
        this.workerRepository = workerRepository;
        this.godRepository = godRepository;
    }

    public Long createPlayer(User user){
        Player player = new Player();
        player.setId(user.getId());
        player.setToken(user.getToken());
        this.playerRepository.save(player);
        return player.getId();
    }

    public God createGodAndSet(Long playerId){

            BASICGOD god = new BASICGOD();
            Player player = this.playerRepository.findById(playerId).get();
            god.setPlayer(player);
            player.setGod(god);
            this.godRepository.save(god);
            this.playerRepository.save(player);
            return god;


    }

    public void createSpecialGodAndSet(Long playerId, String godName){
        Player player = this.playerRepository.findById(playerId).get();
        God god = new God();
        switch (godName) {
            case "ATLAS":
                god = new ATLAS();
                god.setPlayer(player);
                player.setGod(god);
                break;
            case "APOLLO":
                god = new APOLLO();
                god.setPlayer(player);
                player.setGod(god);
                break;
            case "ARTEMIS":
                god = new ARTEMIS();
                god.setPlayer(player);
                player.setGod(god);
                break;
            case "ATHENA":
                god = new ATHENA();
                god.setPlayer(player);
                player.setGod(god);
                break;
            case "DEMETER":
                god = new DEMETER();
                god.setPlayer(player);
                player.setGod(god);
                break;
            case "HEPHAESTUS":
                god= new HEPHAESTUS();
                god.setPlayer(player);
                player.setGod(god);
                break;
            case "HERMES":
                god = new HERMES();
                god.setPlayer(player);
                player.setGod(god);
                break;
            case "PAN":
                god = new PAN();
                god.setPlayer(player);
                player.setGod(god);
                break;
            case "MINOTAUR":
                god = new MINOTAUR();
                god.setPlayer(player);
                player.setGod(god);
                break;
            case "PROMETHEUS":
                god = new PROMETHEUS();
                god.setPlayer(player);
                player.setGod(god);
                break;
        }
        this.godRepository.save(god);
        this.playerRepository.save(player);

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

    public void saveGod(God god){
        this.godRepository.save(god);
    }

    public void initiateWorkers(Long playerId){
        Player player = this.playerRepository.findById(playerId).get();
        Worker worker1 = new Worker();
        worker1.addToPlayers(player);
        workerRepository.save(worker1);
        Worker worker2 = new Worker();
        worker2.addToPlayers(player);
        workerRepository.save(worker2);
        player.addToWorkerList(worker1);
        player.addToWorkerList(worker2);

        //player.setSelectedWorker(worker1); // TODO: randomly choosing worker1 for testing reasons
        playerRepository.save(player);
    }
    public God createGodObject(String god1){
        if(god1.equals("ATLAS")){
            return new ATLAS();
        }
        else return null;
    }

}
