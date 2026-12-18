package com.example.demo.repository;

import com.example.demo.model.entity.RefreshToken;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.Optional;

@Repository
public interface RefreshTokenRepository extends JpaRepository<RefreshToken, Long> {

    Optional<RefreshToken> findByTokenHash(String tokenHash);
    void deleteByTokenHash(String tokenHash);
    boolean existsByAccessTokenIdAndUser_UsernameAndExpiryDateAfter(
            String accessTokenId,
            String username,
            Instant now
    );
}
