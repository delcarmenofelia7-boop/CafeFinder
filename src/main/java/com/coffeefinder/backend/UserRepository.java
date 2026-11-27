package com.coffeefinder.backend;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, String> {
    // Spring Data JPA will automatically write the SQL query for this method
    Optional<User> findByEmail(String email);
}