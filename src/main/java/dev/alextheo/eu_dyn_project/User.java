package dev.alextheo.eu_dyn_project;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Pattern;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * This class represents a user in our system.
 */
@Entity
@Table
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Name cannot be blank")
    @Column(nullable=false)
    @Pattern(regexp = "^[A-Za-z]+$", message = "Name must only contain letters.")
    private String name;

    @NotBlank(message = "Surname cannot be blank")
    @Column(nullable=false)
    @Pattern(regexp = "^[A-Za-z]+$", message = "Surname must only contain letters.")
    private String surname;

    @NotNull(message = "Gender cannot be null")
    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private Gender gender;

    @NotNull(message = "Birthdate cannot be null")
    @Past(message = "Birthdate must be in the past.")
    @Column(nullable = false)
    private LocalDate birthdate;

    // CascadeType.ALL ensures that actions like saving or deleting a User also affect their associated Addresses.
    // This is the non-owning side of the relationship, which is managed by the 'user' field in the Address class.
    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonManagedReference
    private List<Address> addresses = new ArrayList<>();

    /**
     * The constructor of class User (empty).
     */
    @SuppressWarnings("unused")
    public User() {

    }

    /**
     * @return the unique ID of the user.
     */
    public Long getId() {
        return id;
    }

    /**
     * Sets the unique ID of the user.
     * @param id the unique ID to set.
     */
    public void setId(Long id) {
        this.id = id;
    }

    /**
     * @return the (first) name of the user.
     */
    public String getName() {
        return name;
    }

    /**
     * Sets the (first) name of the user.
     * @param name the (first) name of the user to set.
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * @return the surname (last name) of the user.
     */
    public String getSurname() {
        return surname;
    }

    /**
     * Sets the surname (last name) of the user.
     * @param surname the surname (last name) of the user to set.
     */
    public void setSurname(String surname) {
        this.surname = surname;
    }

    /**
     * @return the gender of the user.
     */
    public Gender getGender() {
        return gender;
    }

    /**
     * Sets the gender of the user.
     * @param gender the gender of the user to set.
     */
    public void setGender(Gender gender) {
        this.gender = gender;
    }

    /**
     * @return the birthdate of the user.
     */
    public LocalDate getBirthdate() {
        return birthdate;
    }

    /**
     * Sets the birthdate of the user.
     * @param birthdate the birthdate of the user to set.
     */
    public void setBirthdate(LocalDate birthdate) {
        this.birthdate = birthdate;
    }

    /**
     * @return the addresses associated with the user.
     */
    public List<Address> getAddresses() {
        return addresses;
    }

    /**
     * Sets the addresses of the user.
     * This is generally not recommended for bidirectional relationships, better use addAddress and removeAddress methods.
     * @param addresses the list of addresses to set for the user.
     */
    public void setAddresses(List<Address> addresses) {
        this.addresses = addresses;
    }

    /**
     * Adds an address to the user's list of addresses.
     * Also sets the user on the address object to maintain the bidirectional link.
     * @param address the address to add.
     * @return true if the address was added successfully, false otherwise (e.g. if it's null or already in the list).
     */
    public boolean addAddress(Address address) {
        if (address == null || addresses.contains(address)) {
            return false;
        }
        addresses.add(address);
        address.setUser(this);
        return true;
    }

    /**
     * Removes an address from the user's list of addresses.
     * Also removes the user from the address object to maintain the bidirectional link.
     * @param address the address to remove.
     * @return true if the address was removed successfully, false otherwise.
     */
    public boolean removeAddress(Address address) {
        if (address != null && addresses.remove(address)) {
            address.setUser(null);
            return true;
        }
        return false;
    }

    /**
     * Compares this User object to another object for equality based on their unique ID.
     * @param o the object to compare with.
     * @return true if the IDs are equal, false otherwise.
     */
    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (o == null || this.getClass() != o.getClass())
            return false;
        User user = (User) o;
        return id != null && Objects.equals(id, user.id);
    }

    /**
     * @return the hash code for this User object based on its unique ID.
     */
    @Override
    public int hashCode() {
        if (id != null) {
            return id.hashCode();
        } else {
            return 0;
        }
    }

    /**
     * Returns a String representation of the User object (e.g. for debugging).
     * The string includes the user's ID, name, surname, gender and birthdate.
     * @return a string representation of the object.
     */
    @Override
    public String toString() {
        return "User{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", surname='" + surname + '\'' +
                ", gender=" + gender +
                ", birthdate=" + birthdate +
                '}';
    }
}
