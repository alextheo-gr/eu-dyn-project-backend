package dev.alextheo.eu_dyn_project.service;

import dev.alextheo.eu_dyn_project.Address;
import dev.alextheo.eu_dyn_project.AddressType;
import dev.alextheo.eu_dyn_project.User;
import dev.alextheo.eu_dyn_project.exception.AddressNotFoundException;
import dev.alextheo.eu_dyn_project.exception.UserNotFoundException;
import dev.alextheo.eu_dyn_project.repository.AddressRepository;
import dev.alextheo.eu_dyn_project.repository.UserRepository;
import jakarta.validation.ValidationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Service class for managing all business logic related to the Address entity.
 * This class acts as an intermediary between the controllers and the repositories, providing methods for performing
 * CRUD operations on address data.
 */
@Service
public class AddressService {

    private final AddressRepository addressRepository;
    private final UserRepository userRepository;

    /**
     * Constructs a new AddressService with the specified addressRepository and userRepository using dependency injection.
     * @param addressRepository the repository for accessing and managing address data.
     * @param userRepository the repository for accessing and managing user data.
     */
    public AddressService(AddressRepository addressRepository, UserRepository userRepository) {
        this.addressRepository = addressRepository;
        this.userRepository = userRepository;
    }

    /**
     * Saves an Address entity to the database.
     * @param userId the ID of the user the address belongs to.
     * @param address the Address object to be saved.
     * @return the saved Address object.
     */
    public Address saveAddress(Long userId, Address address) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException("User with ID " + userId + " not found"));
        address.setUser(user);
        return addressRepository.save(address);
    }

    /**
     * Retrieves all addresses for a specific user.
     * @param userId the ID of the user.
     * @return a list of all Address objects for the specified user.
     */
    public List<Address> getAddressesByUserId(Long userId) {
        User user = userRepository.findById(userId).orElseThrow(() -> new UserNotFoundException("User with ID " + userId + " not found"));
        return user.getAddresses();
    }

    /**
     * Retrieves a single address by its ID and checks if it belongs to the specified user.
     * @param userId the ID of the user.
     * @param addressId the ID of the address.
     * @return the Address entity.
     */
    public Address getAddressById(Long userId, Long addressId) {
        Address address = addressRepository.findById(addressId)
                .orElseThrow(() -> new AddressNotFoundException("Address with ID " + addressId + " not found."));
        if (!address.getUser().getId().equals(userId)) {
            throw new AddressNotFoundException("Address with ID " + addressId + " not found for user with ID " + userId + ".");
        }
        return address;
    }

    /**
     * Updates an existing address on the database, if it belongs to the specified user.
     * @param userId the ID of the user.
     * @param addressId the ID of the address to be updated.
     * @param updatedAddress the Address object containing the new values.
     * @return the updated Address object.
     */
    @Transactional
    public Address updateAddress(Long userId, Long addressId, Address updatedAddress) {
        Address existingAddress = addressRepository.findById(addressId)
                .filter(address -> address.getUser().getId().equals(userId))
                .orElseThrow(() -> new AddressNotFoundException("Address with ID " + addressId + " not found for user with ID " + userId));
        existingAddress.setType(updatedAddress.getType());
        existingAddress.setAddress(updatedAddress.getAddress());
        return existingAddress;
    }

    /**
     * Deletes an Address entity from the database, if it belongs to the specified user.
     * @param userId the ID of the user.
     * @param addressId the ID of the address.
     */
    public void deleteAddress(Long userId, Long addressId) {
        Address address = addressRepository.findById(addressId)
                .orElseThrow(() -> new AddressNotFoundException("Address with ID " + addressId + " not found."));
        if (!address.getUser().getId().equals(userId)) {
            throw new AddressNotFoundException("Address with ID " + addressId + " not found for user with ID " + userId + ".");
        }
        addressRepository.delete(address);
    }

    public void prepareAddressesForUser(User user, List<Address> addresses) {
        validateAddresses(addresses);
        for (Address address : addresses){
            address.setUser(user); // set the foreign key
        }
    }

    public void validateAddresses(List<Address> addresses) {
        if (addresses.stream().filter(a -> a.getType() == AddressType.HOME).count() > 1) {
            throw new ValidationException("A user can have at most one home address.");
        }
        if (addresses.stream().filter(a -> a.getType() == AddressType.WORK).count() > 1) {
            throw new ValidationException("A user can have at most one work address.");
        }
    }
}