package dev.alextheo.eu_dyn_project.dto;

import dev.alextheo.eu_dyn_project.Gender;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Pattern;

import java.time.LocalDate;
import java.util.List;

/**
 * Data transfer object for partial updates (PATCH) of User entities.
 */
public class UserPatchDTO {
    @Pattern(regexp = "^[A-Za-z]+$", message = "Name must only contain letters.")
    private String name;

    @Pattern(regexp = "^[A-Za-z]+$", message = "Surname must only contain letters.")
    private String surname;

    private Gender gender;

    @Past(message = "Birthdate must be in the past.")
    private LocalDate birthdate;

    // do not initialize, it must be null if client does not send any addresses
    private List<AddressPatchDTO> addresses;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getSurname() {
        return surname;
    }

    public void setSurname(String surname) {
        this.surname = surname;
    }

    public Gender getGender() {
        return gender;
    }

    public void setGender(Gender gender) {
        this.gender = gender;
    }

    public LocalDate getBirthdate() {
        return birthdate;
    }

    public void setBirthdate(LocalDate birthdate) {
        this.birthdate = birthdate;
    }

    public List<AddressPatchDTO> getAddresses() {
        return addresses;
    }

    public void setAddresses(List<AddressPatchDTO> addresses) {
        this.addresses = addresses;
    }
}
