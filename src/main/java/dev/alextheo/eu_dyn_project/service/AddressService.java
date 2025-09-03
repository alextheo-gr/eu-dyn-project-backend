package dev.alextheo.eu_dyn_project.service;

import dev.alextheo.eu_dyn_project.Address;
import dev.alextheo.eu_dyn_project.User;
import dev.alextheo.eu_dyn_project.dto.AddressPatchDTO;
import dev.alextheo.eu_dyn_project.exception.AddressNotFoundException;
import dev.alextheo.eu_dyn_project.repository.AddressRepository;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * Service class for managing all business logic related to the Address entity.
 * This class acts as an intermediary between the controllers and the repositories, providing methods for performing
 * CRUD operations on address data.
 */
@Service
public class AddressService {

    private final AddressRepository addressRepository;

    /**
     * Constructs a new AddressService with the specified addressRepository using dependency injection.
     * @param addressRepository the repository for accessing and managing address data.
     */
    public AddressService(AddressRepository addressRepository) {
        this.addressRepository = addressRepository;
    }

    /**
     * Assigns a User as the owner of each Address in the given list, ensuring the bidirectional relationship.
     * @param user the User object which owns the addresses.
     * @param addresses the list of addresses to be linked to said user.
     */
    public void assignUserToAddresses(User user, List<Address> addresses) {
        for (Address address : addresses){
            address.setUser(user); // set the foreign key
        }
    }

    /**
     * Fully updates a user's addresses. If an address has no ID, it is treated as a new address and linked to the user.
     * If the address has an ID, the method attempts to fetch the existing address belonging to the user.
     * If found, it updates its fields. If not found, an {@link AddressNotFoundException} is thrown.
     * @param user the User object to be updated.
     * @param addresses the new list of addresses for the user.
     * @return the new list of addresses.
     */
    public List<Address> updateUserAddresses(User user, List<Address> addresses) {
        List<Address> newAddresses = new ArrayList<>();
        for (Address address : addresses) {
            if (address.getId() == null) {
                // new address
                address.setUser(user);
                newAddresses.add(address);
            } else {
                // update existing
                Address existingAddress = addressRepository.findById(address.getId())
                        .filter(a -> a.getUser().getId().equals(user.getId()))
                        .orElseThrow(() -> new AddressNotFoundException(
                                "Address with ID " + address.getId() + " not found for user " + user.getId()
                        ));
                existingAddress.setAddress(address.getAddress());
                existingAddress.setType(address.getType());
                newAddresses.add(existingAddress);
            }
        }
        return newAddresses;
    }

    /**
     * Partially updates a user's addresses. If the DTO contains an ID, the method attempts to fetch the existing address
     * belonging to the user. If found, it updates its fields. If not found, an {@link AddressNotFoundException} is thrown.
     * If the DTO does not contain an ID, it is treated as a new address and linked to the user.
     * Note: this method handles additions and updates, but will NOT delete any addresses that are not included in
     * the request. Instead, deletions should be done through a separate DELETE endpoint.
     * @param user the User entity whose addresses are being patched.
     * @param addresses a list of AddressPatchDTO objects representing the addresses to add or update.
     */
    public void partialUpdateUserAddresses(User user, List<AddressPatchDTO> addresses) {
        for (AddressPatchDTO updatedAddress : addresses) {
            if (updatedAddress.getId() != null) {
                Address existingAddress = user.getAddresses().stream()
                        .filter(a -> a.getId().equals(updatedAddress.getId()))
                        .findFirst()
                        .orElseThrow(() -> new AddressNotFoundException(
                                "Address with ID " + updatedAddress.getId() + " not found for user " + user.getId()));
                if (updatedAddress.getType() != null) {
                    existingAddress.setType(updatedAddress.getType());
                }
                if (updatedAddress.getAddress() != null) {
                    existingAddress.setAddress(updatedAddress.getAddress());
                }
            } else {
                // Address has no ID: it's a new address to be added
                // Map DTO to entity so we can save the address
                Address newAddress = new Address();
                newAddress.setType(updatedAddress.getType());
                newAddress.setAddress(updatedAddress.getAddress());
                user.addAddress(newAddress);
            }
        }
    }
}