package dev.alextheo.eu_dyn_project.service;

import dev.alextheo.eu_dyn_project.Address;
import dev.alextheo.eu_dyn_project.AddressType;
import dev.alextheo.eu_dyn_project.User;
import dev.alextheo.eu_dyn_project.dto.AddressPatchDTO;
import dev.alextheo.eu_dyn_project.dto.UserPatchDTO;
import dev.alextheo.eu_dyn_project.exception.AddressNotFoundException;
import dev.alextheo.eu_dyn_project.repository.AddressRepository;
import dev.alextheo.eu_dyn_project.repository.UserRepository;
import dev.alextheo.eu_dyn_project.exception.UserNotFoundException;
import jakarta.validation.ValidationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

/**
 * Service class for managing all business logic related to the User entity.
 * This class acts as an intermediary between the controllers and the repositories, providing methods for performing
 * CRUD operations on user data, including their associated addresses.
 */
@Service
public class UserService {

    private final UserRepository userRepository;
    private final AddressRepository addressRepository;

    /**
     * Constructs a new UserService with the specified UserRepository using dependency injection.
     * @param userRepository the repository for accessing and managing user data.
     */
    public UserService(UserRepository userRepository, AddressRepository addressRepository) {
        this.userRepository = userRepository;
        this.addressRepository = addressRepository;
    }

    /**
     * Saves a User entity to the database.
     * @param user the User object to be saved.
     * @return the saved User object.
     */
    public User saveUser(User user) {
        if (user.getAddresses().stream().filter(a -> a.getType() == AddressType.HOME).count() > 1) {
            throw new ValidationException("A user can have at most one home address.");
        }
        if (user.getAddresses().stream().filter(a -> a.getType() == AddressType.WORK).count() > 1) {
            throw new ValidationException("A user can have at most one work address.");
        }
        // set the foreign key in the address table
        if (user.getAddresses() != null)
            for (Address address : user.getAddresses())
                address.setUser(user);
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
        List<Address> newAddresses = new ArrayList<>();
        for (Address address : updatedUser.getAddresses()) {
            if (address.getId() == null) {
                // new address
                address.setUser(existingUser);
                newAddresses.add(address);
            } else {
                // update existing
                Address existingAddress = addressRepository.findById(address.getId())
                        .orElseThrow(() -> new AddressNotFoundException("Address with ID " + address.getId() +" not found for this user."));
                existingAddress.setAddress(address.getAddress());
                existingAddress.setType(address.getType());
                newAddresses.add(existingAddress);
            }
        }
        existingUser.setAddresses(newAddresses);
        return userRepository.save(existingUser);
    }

    /**
     * Partially updates a user's info by performing a safe PATCH operation.
     * Regarding addresses, it handles additions and updates, but will NOT delete any addresses that are not included in
     * the request. Instead, deletions should be done through a separate DELETE endpoint.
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
            for (AddressPatchDTO updatedAddress : updatedUser.getAddresses()) {
                if (updatedAddress.getId() != null) {
                    boolean foundMatch = false;
                    for (Address existingAddress : existingUser.getAddresses()) {
                        if (existingAddress.getId().equals(updatedAddress.getId())) {
                            if (updatedAddress.getType() != null)
                                existingAddress.setType(updatedAddress.getType());
                            if (updatedAddress.getAddress() != null)
                                existingAddress.setAddress(updatedAddress.getAddress());
                            foundMatch = true;
                            break;
                        }
                    }
                    if (!foundMatch)
                        throw new AddressNotFoundException("Address with ID " + updatedAddress.getId() + " not found for this user.");
                } else {
                    // Address has no ID: it's a new address to be added
                    // Map DTO to entity so we can save the address
                    Address newAddress = new Address();
                    newAddress.setType(updatedAddress.getType());
                    newAddress.setAddress(updatedAddress.getAddress());
                    existingUser.addAddress(newAddress);
                }
            }
        }
        return userRepository.save(existingUser);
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
