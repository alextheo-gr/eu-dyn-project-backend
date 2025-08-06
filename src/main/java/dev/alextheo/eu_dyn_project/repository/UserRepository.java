package dev.alextheo.eu_dyn_project.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import dev.alextheo.eu_dyn_project.User;

public interface UserRepository extends JpaRepository<User,Long> {

}
