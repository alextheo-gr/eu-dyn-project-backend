package dev.alextheo.eu_dyn_project.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import dev.alextheo.eu_dyn_project.Address;

public interface AddressRepository extends JpaRepository<Address,Long> {

}
