package dev.alextheo.eu_dyn_project;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.util.List;

@Entity
@Table
public class User {
    @Id
    @GeneratedValue
    private Long id;
    @Column(nullable=false)
    private String name;
    @Column(nullable=false)
    private String surname;
    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private Gender gender;
    @Column(nullable = false)
    private LocalDate birthdate;
    // CascadeType.ALL ensures that actions like saving or deleting a User also affect their associated Addresses.
    // This is the non-owning side of the relationship, which is managed by the 'user' field in the Address class.
    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL)
    private List<Address> addresses;

    public User(){

    }
    public Long getId(){
        return id;
    }
    public void setId(Long id){
        this.id = id;
    }
    public String getName(){
        return name;
    }
    public void setName(String name){
        this.name = name;
    }
    public String getSurname(){
        return surname;
    }
    public void setSurname(String surname){
        this.surname = surname;
    }
    public Gender getGender(){
        return gender;
    }
    public void setGender(Gender gender){
        this.gender = gender;
    }
    public LocalDate getBirthdate(){
        return birthdate;
    }
    public void setBirthdate(LocalDate birthdate){
        this.birthdate = birthdate;
    }
    public List<Address> getAddresses() {
        return addresses;
    }
    public void setAddresses(List<Address> addresses) {
        this.addresses = addresses;
    }
}
