package org.example.boundandco.repository;

import org.example.boundandco.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/**
 * Data access layer for User.
 * Spring Data JPA generates SQL automatically — no queries to write.
 */
public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);
}

