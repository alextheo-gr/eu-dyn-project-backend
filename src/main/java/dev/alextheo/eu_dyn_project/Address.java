package dev.alextheo.eu_dyn_project;

import com.fasterxml.jackson.annotation.JsonBackReference;
import jakarta.persistence.*;

/**
 * This class represents an address in our system.
 */
@Entity
@Table(uniqueConstraints = @UniqueConstraint(columnNames = {"user_id", "type"}))
public class Address {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    @JsonBackReference
    private User user;

    @Enumerated(EnumType.STRING)
    private AddressType type;

    private String address;

    /**
     * The constructor of class Address (empty).
     */
    public Address() {

    }

    /**
     * @return the unique ID of the address.
     */
    public Long getId() {
        return id;
    }

    /**
     * Sets the unique ID of the address.
     * @param id the unique ID to set.
     */
    public void setId(Long id) {
        this.id = id;
    }

    /**
     * @return the user object to which this address belongs.
     */
    public User getUser() {
        return user;
    }

    /**
     * Sets the user associated with this address.
     * @param user the User object to set.
     */
    public void setUser(User user) {
        this.user = user;
    }

    /**
     * @return the type of the address (WORK/HOME).
     */
    public AddressType getType() {
        return type;
    }

    /**
     * Sets the type of the address.
     * @param type the type of the address (WORK/HOME).
     */
    public void setType(AddressType type) {
        this.type = type;
    }

    /**
     * @return the actual address info, which is a String.
     */
    public String getAddress() {
        return address;
    }

    /**
     * Sets the address.
     * @param address the actual address info (a String) to set.
     */
    public void setAddress(String address) {
        this.address = address;
    }
}
