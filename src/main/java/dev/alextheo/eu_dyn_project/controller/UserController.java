package dev.alextheo.eu_dyn_project.controller;

import dev.alextheo.eu_dyn_project.AddressType;
import dev.alextheo.eu_dyn_project.User;
import dev.alextheo.eu_dyn_project.dto.UserPatchDTO;
import dev.alextheo.eu_dyn_project.service.UserService;
import jakarta.validation.Valid;
import jakarta.validation.ValidationException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * This class provides a RESTful API for performing CRUD operations on users. It handles incoming HTTP requests and
 * assigns the business logic to UserService.
 */
@RestController
@RequestMapping("/api/users")
@CrossOrigin(origins = "http://localhost:4200")
public class UserController {

    private final UserService userService;

    /**
     * Constructs a new UserController with the specified UserService using dependency injection.
     * @param userService the service for managing user data.
     */
    @Autowired
    @SuppressWarnings("unused")
    public UserController(UserService userService) {
        this.userService = userService;
    }

    /**
     * Creates a new user.
     * @param user the User object from the request body.
     * @return the created user.
     */
    @PostMapping
    public ResponseEntity<User> createUser(@Valid @RequestBody User user) {
        if (user.getAddresses().stream().filter(a -> a.getType() == AddressType.HOME).count() > 1) {
            throw new ValidationException("A user can have at most one home address.");
        }
        if (user.getAddresses().stream().filter(a -> a.getType() == AddressType.WORK).count() > 1) {
            throw new ValidationException("A user can have at most one work address.");
        }
        User savedUser = userService.saveUser(user);
        return new ResponseEntity<>(savedUser, HttpStatus.CREATED);
    }

    /**
     * Retrieves all users.
     * @return a list of all users.
     */
    @GetMapping
    public ResponseEntity<List<User>> getUsers() {
        return new ResponseEntity<>(userService.getUsers(), HttpStatus.OK);
    }

    /**
     * Retrieves a user.
     * @param id the ID of said user.
     * @return the user.
     */
    @GetMapping("/{id}")
    public ResponseEntity<User> getUser(@PathVariable Long id) {
        return new ResponseEntity<>(userService.getUser(id), HttpStatus.OK);
    }

    /**
     * Updates a user.
     * @param id the ID of said user.
     * @param user the user to be updated.
     * @return the updated user.
     */
    @PutMapping("/{id}")
    public ResponseEntity<User> updateUser(@PathVariable Long id, @Valid @RequestBody User user) {
        return new ResponseEntity<>(userService.updateUser(id, user), HttpStatus.OK);
    }

    /**
     * Partially updates a user.
     * @param id the ID of said user.
     * @param user the user to be updated.
     * @return the updated user.
     */
    @PatchMapping("/{id}")
    public ResponseEntity<User> patchUser(@PathVariable Long id, @Valid @RequestBody UserPatchDTO user) {
        return new ResponseEntity<>(userService.partialUpdateUser(id, user), HttpStatus.OK);
    }

    /**
     * Deletes a user.
     * @param id the ID of said user.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteUser(@PathVariable Long id) {
        userService.deleteUser(id);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }
}
