package ch.uzh.ifi.seal.soprafs19.controller;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.*;
import ch.uzh.ifi.seal.soprafs19.entity.User;
import ch.uzh.ifi.seal.soprafs19.service.UserService;
import org.springframework.http.HttpStatus;
import org.springframework.hateoas.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import static org.springframework.hateoas.mvc.ControllerLinkBuilder.linkTo;
import static org.springframework.hateoas.mvc.ControllerLinkBuilder.methodOn;

@RestController
public class   UserController {
    private final UserService service;

    UserController(UserService service) {
        this.service = service;
    }

    @GetMapping("/users")
    Resources<Resource<User>> getAllUsers() {

        List<Resource<User>> users = StreamSupport.stream(this.service.getUsers().spliterator(), false)
                .map(user -> new Resource<>(user,
                        linkTo(methodOn(UserController.class).getOneUser(user.getId())).withSelfRel(),
                        linkTo(methodOn(UserController.class).getAllUsers()).withRel("users")))
                .collect(Collectors.toList());

        return new Resources<>(users,
                linkTo(methodOn(UserController.class).getAllUsers()).withSelfRel());
    }


    @PostMapping("/users")
    @ResponseStatus(HttpStatus.CREATED)
    @ResponseBody
    Resource<User> createUser(@RequestBody User newUser) {
        if (this.service.hasUsername(newUser.getUsername())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,"User already exists.");
        }

        User user = this.service.createUser(newUser);

        return new Resource<>(user,
                linkTo(methodOn(UserController.class).getOneUser(user.getId())).withSelfRel(),
                linkTo(methodOn(UserController.class).getAllUsers()).withRel("users"));
    }


    @GetMapping("/users/{id}")
    Resource<User> getOneUser(@PathVariable Long id) {

        Optional<User> user = this.service.getUser(id);
        if(user.isEmpty()){throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Cannot find user [getOneUser()]");}
        return new Resource<>(user.get(),
                linkTo(methodOn(UserController.class).getOneUser(id)).withSelfRel(),
                linkTo(methodOn(UserController.class).getAllUsers()).withRel("users"));
    }


    //Added by Ivo temporarily TODO: doesn't work properly in Postman
    @GetMapping("/users/token/{token}")
    Resource<User> getOneUserbyToken(@PathVariable String token) {
        Optional<User> user = this.service.getUserByToken(token);
        if(user.isEmpty()){throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Cannot find user [getOneUserbyToken()]");}

        return new Resource<>(user.get(),
                linkTo(methodOn(UserController.class).getOneUserbyToken(token)).withSelfRel(),
                linkTo(methodOn(UserController.class).getAllUsers()).withRel("users"));
    }


    @PutMapping("/users/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    User updateUser(@PathVariable Long id, @RequestBody User changedUser) {
        Optional<User> currentUser = this.service.getUser(id);
        if(currentUser.isEmpty()){throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Cannot find user [updateUser()]");}
        if (! currentUser.get().getToken().equals(changedUser.getToken())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You can only edit your own profile [updateUser()]");
        }

        if (this.service.hasUsername(changedUser.getUsername())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "This username is already taken [updateUser()]");
        }
        return this.service.updateUser(currentUser.get(), changedUser);
    };


    @PostMapping("/login")
    @ResponseStatus(HttpStatus.ACCEPTED)
    User authenticate(@RequestBody User possibleUser) {
        Optional<User> user = this.service.getUserByusername(possibleUser.getUsername());
        if(user.isEmpty()){throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Cannot find user [authenticate()]");}

        if (!user.get().getPassword().equals(possibleUser.getPassword())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED,"password not correct! [authenticate()]");
        }
        return this.service.authenticateUser(user.get());
    };


    @PostMapping("/login/{id}")
    @ResponseStatus(HttpStatus.ACCEPTED)
    User logout(@PathVariable Long id) {
        Optional<User> user = this.service.getUser(id);
        if(user.isEmpty()){throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Cannot find user [logout()]");}
        return this.service.logoutUser(user.get());
    };
}