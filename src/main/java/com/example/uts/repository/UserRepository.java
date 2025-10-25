package com.example.uts.repository;

import com.example.uts.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    // Spring Data JPA akan otomatis mengerti ini:
    // "SELECT * FROM users WHERE username = ?"
    Optional<User> findByUsername(String username);

    // Spring Data JPA juga akan mengerti ini:
    // "SELECT COUNT(*) > 0 FROM users WHERE username = ?"
    Boolean existsByUsername(String username);

    // Dan ini:
    // "SELECT COUNT(*) > 0 FROM users WHERE email = ?"
    Boolean existsByEmail(String email);

}
