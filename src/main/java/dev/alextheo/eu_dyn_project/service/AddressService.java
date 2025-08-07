package dev.alextheo.eu_dyn_project.service;

import dev.alextheo.eu_dyn_project.Address;
import dev.alextheo.eu_dyn_project.User;
import dev.alextheo.eu_dyn_project.repository.AddressRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AddressService {

    private final AddressRepository addressRepository;

    @Autowired
    public AddressService(AddressRepository addressRepository){
        this.addressRepository = addressRepository;
    }

    /**
     * Saves an Address entity to the database
     * @param address the Address object to be saved
     * @return the saved Address object
     */
    public Address saveAddress(Address address){
        // add logic
        return addressRepository.save(address);
    }

    /**
     * Retrieves all Address entities from the database
     * @return a list of all Address objects
     */
    public List<Address> getAddresses(){
        return addressRepository.findAll();
    }

    /**
     * Retrieves an Address entity from the database
     * @param id the ID of said Address entity
     * @return the Address entity
     */
    public Address getAddress(Long id){
        return addressRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("Address with ID " + id + " not found"));
    }

    /**
     * Updates an existing Address on the database
     * @param id the ID of said Address entity
     * @param updatedAddress the Address object containing the new values
     * @return the updated Address object
     */
    public Address updateAddress(Long id, Address updatedAddress){
        Address existingAddress = addressRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("Address with ID " + id + " not found"));
        existingAddress.setType(updatedAddress.getType());
        existingAddress.setAddress(updatedAddress.getAddress());
        return addressRepository.save(existingAddress);
    }

    /**
     * Deletes an Address entity from the database
     * @param id the ID of said Address entity
     */
    public void deleteAddress(Long id){
        addressRepository.deleteById(id);
    }
}
