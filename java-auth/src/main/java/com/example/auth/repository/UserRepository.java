package com.example.auth.repository;

import com.example.auth.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/**
 * Spring Data JPA repository for {@link User} entities.
 *
 * <p>Provides standard CRUD operations via {@link JpaRepository} plus
 * username-based lookup and existence check used during registration and login.
 */
public interface UserRepository extends JpaRepository<User, Long> {

    /**
     * Looks up a user by their unique username.
     *
     * @param username the username to search for (case-sensitive)
     * @return an {@link Optional} containing the user, or empty if not found
     */
    Optional<User> findByUsername(String username);

    /**
     * Checks whether a user with the given username already exists, without
     * loading the full entity. Used during registration to detect duplicates.
     *
     * @param username the username to check
     * @return {@code true} if a record with that username exists
     */
    boolean existsByUsername(String username);
}
