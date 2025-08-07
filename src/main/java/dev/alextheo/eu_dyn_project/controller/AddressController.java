package dev.alextheo.eu_dyn_project.controller;

import dev.alextheo.eu_dyn_project.Address;
import dev.alextheo.eu_dyn_project.service.AddressService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/addresses")
public class AddressController {

    private final AddressService addressService;

    @Autowired
    public AddressController(AddressService addressService){
        this.addressService = addressService;
    }

    /**
     * Creates a new address
     * @param address the Address object from the request body
     * @return the created address
     */
    @PostMapping
    public ResponseEntity<Address> createAddress(@RequestBody Address address){
        return new ResponseEntity<Address>(addressService.saveAddress(address), HttpStatus.CREATED);
    }

    /**
     * Retrieves all addresses
     * @return a list of all addresses
     */
    @GetMapping
    public ResponseEntity<List<Address>> getAddresses(){
        return new ResponseEntity<List<Address>>(addressService.getAddresses(), HttpStatus.OK);
    }

    /**
     * Retrieves an address
     * @param id the ID of said address
     * @return the address
     */
    @GetMapping("/{id}")
    public ResponseEntity<Address> getAddress(@PathVariable Long id){
        return new ResponseEntity<Address>(addressService.getAddress(id), HttpStatus.OK);
    }

    /**
     * Updates an address
     * @param id the ID of said address
     * @param address the address to be updated
     * @return the updated address
     */
    @PutMapping("/{id}")
    public ResponseEntity<Address> updateAddress(@PathVariable Long id, @RequestBody Address address){
        return new ResponseEntity<Address>(addressService.updateAddress(id,address), HttpStatus.OK);
    }

    /**
     * Deletes an address
     * @param id the ID of said address
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAddress(@PathVariable Long id){
        return new ResponseEntity<Void>(HttpStatus.NO_CONTENT);
    }
}
