package com.example.auth.repository;

import com.example.auth.entity.RefreshToken;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

/**
 * Spring Data JPA repository for {@link RefreshToken} entities.
 *
 * <p>Provides token lookup (used during refresh) and deletion (used during
 * logout and expired-token cleanup).
 */
public interface RefreshTokenRepository extends JpaRepository<RefreshToken, Long> {

    /**
     * Finds a refresh token by its opaque token string.
     *
     * @param token the opaque token value
     * @return an {@link Optional} containing the entity, or empty if not found
     */
    Optional<RefreshToken> findByToken(String token);

    /**
     * Deletes a refresh token by its opaque token string using a bulk JPQL
     * delete, avoiding the extra SELECT that a derived {@code deleteBy} method
     * would issue.
     *
     * <p>The calling method must run within a transaction.
     *
     * @param token the opaque token value to remove
     */
    @Modifying
    @Query("DELETE FROM RefreshToken rt WHERE rt.token = :token")
    void deleteByToken(@Param("token") String token);
}
