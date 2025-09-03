package dev.alextheo.eu_dyn_project.service;

import dev.alextheo.eu_dyn_project.Address;
import dev.alextheo.eu_dyn_project.User;
import dev.alextheo.eu_dyn_project.dto.UserPatchDTO;
import dev.alextheo.eu_dyn_project.repository.UserRepository;
import dev.alextheo.eu_dyn_project.exception.UserNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Service class for managing all business logic related to the User entity.
 * This class acts as an intermediary between the controllers and the repositories, providing methods for performing
 * CRUD operations on user data. It also delegates address-related business logic to
 * {@link dev.alextheo.eu_dyn_project.service.AddressService} for handling user associated addresses.
 */
@Service
public class UserService {

    private final UserRepository userRepository;
    private final AddressService addressService;

    /**
     * Constructs a new UserService with the specified UserRepository using dependency injection.
     * @param userRepository the repository for accessing and managing user data.
     * @param addressService the service responsible for performing address-related operations.
     */
    public UserService(UserRepository userRepository, AddressService addressService) {
        this.userRepository = userRepository;
        this.addressService = addressService;
    }

    /**
     * Saves a User entity to the database.
     * If needed, calls the appropriate AddressService method to set the foreign key for each Address.
     * @param user the User object to be saved.
     * @return the saved User object.
     */
    public User saveUser(User user) {
        if (user.getAddresses() != null && !user.getAddresses().isEmpty()) {
            addressService.assignUserToAddresses(user, user.getAddresses());
        }
        return userRepository.save(user);
    }

    /**
     * Retrieves all User entities from the database.
     * @return a list of all User objects.
     */
    public List<User> getUsers() {
        return userRepository.findAll();
    }

    /**
     * Retrieves a User entity from the database.
     * @param id the ID of said User entity.
     * @return the User object.
     */
    public User getUser(Long id) {
        return userRepository.findById(id).orElseThrow(() -> new UserNotFoundException("User with ID " + id + " not found"));
    }

    /**
     * Updates an existing User entity on the database.
     * If needed, calls the appropriate AddressService method to update the addresses. Specifically, if updatedUser.getAddresses() is:
     * 1) null --> no change
     * 2) empty list --> removes all current addresses producing an empty list.
     * 3) non-empty list --> replaces all current addresses with the new ones.
     * @param id the ID of said User entity.
     * @param updatedUser the User object containing the new values.
     * @return the updated User object.
     */
    @Transactional
    public User updateUser(Long id, User updatedUser) {
        User existingUser = userRepository.findById(id).orElseThrow(() -> new UserNotFoundException("User with ID " + id + " not found"));
        existingUser.setName(updatedUser.getName());
        existingUser.setSurname(updatedUser.getSurname());
        existingUser.setGender(updatedUser.getGender());
        existingUser.setBirthdate(updatedUser.getBirthdate());
        if (updatedUser.getAddresses() != null) {
            List<Address> updatedAddresses = addressService.updateUserAddresses(existingUser, updatedUser.getAddresses());
            existingUser.getAddresses().clear();
            existingUser.getAddresses().addAll(updatedAddresses);
        }
        return existingUser;
    }

    /**
     * Partially updates a user's info by performing a safe PATCH operation. Fields set to null are ignored.
     * If needed, calls the appropriate AddressService method to update the addresses. Note that addresses here can only
     * be added or updated, not removed.
     * @param id the ID of the user to be updated.
     * @param updatedUser a User object containing the fields and addresses to be updated.
     * @return the updated User object as it exists in the database after the transaction.
     */
    @Transactional
    public User partialUpdateUser(Long id, UserPatchDTO updatedUser) {
        User existingUser = userRepository.findById(id).orElseThrow(() -> new UserNotFoundException("User with ID " + id + " not found"));
        if (updatedUser.getName() != null)
            existingUser.setName(updatedUser.getName());
        if (updatedUser.getSurname() != null)
            existingUser.setSurname(updatedUser.getSurname());
        if (updatedUser.getGender() != null)
            existingUser.setGender(updatedUser.getGender());
        if (updatedUser.getBirthdate() != null)
            existingUser.setBirthdate(updatedUser.getBirthdate());
        if (updatedUser.getAddresses() != null) {
            addressService.partialUpdateUserAddresses(existingUser, updatedUser.getAddresses());
        }
        return existingUser;
    }

    /**
     * Deletes a User entity from the database.
     * @param id the ID of said User entity.
     */
    public void deleteUser(Long id) {
        if (!userRepository.existsById(id))
            throw new UserNotFoundException("User with ID " + id + " not found");
        userRepository.deleteById(id);
    }
}
