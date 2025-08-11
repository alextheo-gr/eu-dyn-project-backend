package dev.alextheo.eu_dyn_project.service;

import dev.alextheo.eu_dyn_project.Address;
import dev.alextheo.eu_dyn_project.User;
import dev.alextheo.eu_dyn_project.exception.AddressNotFoundException;
import dev.alextheo.eu_dyn_project.repository.AddressRepository;
import dev.alextheo.eu_dyn_project.repository.UserRepository;
import dev.alextheo.eu_dyn_project.exception.UserNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final AddressRepository addressRepository;
    private final AddressService addressService;

    @Autowired
    public UserService(UserRepository userRepository, AddressRepository addressRepository, AddressService addressService) {
        this.userRepository = userRepository;
        this.addressRepository = addressRepository;
        this.addressService = addressService;
    }

    /**
     * Saves a User entity to the database
     * @param user the User object to be saved
     * @return the saved User object
     */
    public User saveUser(User user){
        // set the foreign key in the address table
        if (user.getAddresses() != null)
            for (Address address : user.getAddresses())
                address.setUser(user);
        return userRepository.save(user);
    }

    /**
     * Retrieves all User entities from the database
     * @return a list of all User objects
     */
    public List<User> getUsers(){
        return userRepository.findAll();
    }

    /**
     * Retrieves a User entity from the database
     * @param id the ID of said User entity
     * @return the User object
     */
    public User getUser(Long id){
        return userRepository.findById(id).orElseThrow(() -> new UserNotFoundException("User with ID " + id + " not found"));
    }

    /**
     * Updates an existing User entity on the database
     * @param id the ID of said User entity
     * @param updatedUser the User object containing the new values
     * @return the updated User object
     */
    @Transactional
    public User updateUser(Long id, User updatedUser) {
        User existingUser = userRepository.findById(id).orElseThrow(() -> new UserNotFoundException("User with ID " + id + " not found"));
        existingUser.setName(updatedUser.getName());
        existingUser.setSurname(updatedUser.getSurname());
        existingUser.setGender(updatedUser.getGender());
        existingUser.setBirthdate(updatedUser.getBirthdate());
        if (updatedUser.getAddresses() != null) {
            for (Address updatedAddress : updatedUser.getAddresses()) {
                if (updatedAddress.getId() != null && existingUser.getAddresses().stream().noneMatch(a -> a.getId().equals(updatedAddress.getId()))) {
                    throw new AddressNotFoundException("Address with ID " + updatedAddress.getId() + " not found for this user.");
                }
            }
        }
        existingUser.getAddresses().clear();
        if (updatedUser.getAddresses() != null) {
            for (Address newAddress : updatedUser.getAddresses()) {
                existingUser.addAddress(newAddress);
            }
        }
        return userRepository.save(existingUser);
    }

    /**
     * Deletes a User entity from the database
     * @param id the ID of said User entity
     */
    public void deleteUser(Long id){
        if (!userRepository.existsById(id))
            throw new UserNotFoundException("User with ID " + id + " not found");
        userRepository.deleteById(id);
    }
}
