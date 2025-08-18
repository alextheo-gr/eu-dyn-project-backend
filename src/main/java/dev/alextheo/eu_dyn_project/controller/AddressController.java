package dev.alextheo.eu_dyn_project.controller;

import dev.alextheo.eu_dyn_project.Address;
import dev.alextheo.eu_dyn_project.service.AddressService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * This class provides a RESTful API for performing CRUD operations on addresses. It handles incoming HTTP requests and
 * assigns the business logic to AddressService.
 */
@RestController
@RequestMapping("/api/users/{userId}/addresses")
@CrossOrigin(origins = "http://localhost:4200")
public class AddressController {

    private final AddressService addressService;

    /**
     * Constructs a new AddressController with the specified AddressService using dependency injection.
     * @param addressService the service for managing address data.
     */
    @Autowired
    @SuppressWarnings("unused")
    public AddressController(AddressService addressService){
        this.addressService = addressService;
    }

    /**
     * Creates a new address.
     * @param userId the ID of the user to whom the address will be added.
     * @param address the Address object from the request body.
     * @return the created address.
     */
    @PostMapping
    public ResponseEntity<Address> createAddress(@PathVariable Long userId, @RequestBody Address address){
        return new ResponseEntity<>(addressService.saveAddress(userId, address), HttpStatus.CREATED);
    }

    /**
     * Retrieves all addresses for a specified user.
     * @param userId the ID of said user.
     * @return a list of all the user's addresses.
     */
    @GetMapping
    public ResponseEntity<List<Address>> getAddresses(@PathVariable Long userId){
        return new ResponseEntity<>(addressService.getAddressesByUserId(userId), HttpStatus.OK);
    }

    /**
     * Retrieves a single address by its ID if it belongs to the specified user.
     * @param userId the ID of said user.
     * @param addressId the ID of said address.
     * @return the Address object.
     */
    @GetMapping("/{addressId}")
    public ResponseEntity<Address> getAddress(@PathVariable Long userId, @PathVariable Long addressId){
        return new ResponseEntity<>(addressService.getAddressById(userId, addressId), HttpStatus.OK);
    }

    /**
     * Updates an existing address for the specified user.
     * @param userId the ID of said user.
     * @param addressId the ID of said address.
     * @param address the address to be updated.
     * @return the updated address.
     */
    @PutMapping("/{addressId}")
    public ResponseEntity<Address> updateAddress(@PathVariable Long userId,@PathVariable Long addressId, @RequestBody Address address){
        return new ResponseEntity<>(addressService.updateAddress(userId, addressId, address), HttpStatus.OK);
    }

    /**
     * Deletes an address for the specified user.
     * @param userId the ID of said user.
     * @param addressId the ID of said address.
     */
    @DeleteMapping("/{addressId}")
    public ResponseEntity<Void> deleteAddress(@PathVariable Long userId, @PathVariable Long addressId){
        addressService.deleteAddress(userId, addressId);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }
}
