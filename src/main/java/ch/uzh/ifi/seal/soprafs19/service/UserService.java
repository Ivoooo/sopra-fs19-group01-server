package ch.uzh.ifi.seal.soprafs19.service;
import ch.uzh.ifi.seal.soprafs19.constant.UserStatus;
import ch.uzh.ifi.seal.soprafs19.entity.User;
import ch.uzh.ifi.seal.soprafs19.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@Transactional
public class UserService {

    private final Logger log = LoggerFactory.getLogger(UserService.class);

    private final UserRepository userRepository;


    @Autowired
    public UserService(@Qualifier("userRepository") UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public Iterable<User> getUsers() {
        return this.userRepository.findAll();
    }

    public Optional<User> getUser(Long id) {return this.userRepository.findById(id);}

    public Optional<User> getUserByusername(String user) {return this.userRepository.findByUsername(user);}

    public Optional<User> getUserByToken(String token) {return this.userRepository.findByToken(token);}

    public boolean hasUsername(String username) {return this.userRepository.existsByUsername(username);}

    public void freeUserFromGame(User user){
        user.setChallengedInGame(null);
        this.userRepository.save(user);
    }

    public User createUser(User newUser) {
        newUser.setToken(UUID.randomUUID().toString());
        newUser.setStatus(UserStatus.ONLINE);
        newUser.setCreationDate(LocalDateTime.now());
        userRepository.save(newUser);
        log.debug("Created Information for User: {}", newUser);
        return newUser;
    }

    public void increaseUserScoreByPlayerId(Long playerId){
        User user = this.userRepository.findById(playerId).get();
        user.increaseScore();
        this.userRepository.save(user);
    }

    public void authenticate(Long id, String token){
        Optional<User> user = this.userRepository.findById(id);
        if (user.isEmpty()){
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "user with given id not found!");
        }

        if(!user.get().getToken().equals(token)){
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "User is not authorized.FindById doesn't match token. [authenticate()]");
        }
    }

    public User findUserByToken(String token){
        return this.userRepository.findByToken(token).get();
    }

    public List<User> getScoreBoard(){
        return this.userRepository.findTop5OrderByScore();
    }

    public User updateUser(User user, User changedUser) {
        if (changedUser.getUsername() != null && !changedUser.getUsername().isEmpty()) {
            user.setUsername(changedUser.getUsername());
        }

        if (changedUser.getBirthdayDate() != null && !changedUser.getBirthdayDate().toString().isEmpty()) {
            user.setBirthdayDate(changedUser.getBirthdayDate());
        }

        if (changedUser.getName() != null && !changedUser.getName().isEmpty()) {
            user.setName(changedUser.getName());
        }
        if (changedUser.getPassword() != null && !changedUser.getPassword().isEmpty()) {
            user.setPassword(changedUser.getPassword());
        }
        user.setStatus(changedUser.getStatus());
        userRepository.save(user);
        return user;
    }

    public void saveUser(User user){
        this.userRepository.save(user);
    }
}
