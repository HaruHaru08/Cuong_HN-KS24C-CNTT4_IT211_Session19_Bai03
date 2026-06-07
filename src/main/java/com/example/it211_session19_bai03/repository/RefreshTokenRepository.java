package com.example.it211_session19_bai03.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import com.example.it211_session19_bai03.model.entity.RefreshToken;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Repository
public interface RefreshTokenRepository extends JpaRepository<RefreshToken, Long> {
    Optional<RefreshToken> findByToken(String token);

    Optional<RefreshToken> findByTokenAndDeviceId(String token, String deviceId);

    List<RefreshToken> findByUsername(String username);

    List<RefreshToken> findByUsernameAndRevokedFalse(String username);

    @Modifying
    @Transactional
    void deleteByUsername(String username);

    @Modifying
    @Transactional
    void deleteByUsernameAndDeviceId(String username, String deviceId);

    @Modifying
    @Transactional
    @Query("UPDATE RefreshToken rt SET rt.revoked = true WHERE rt.username = :username")
    void revokeAllByUsername(String username);

    @Modifying
    @Transactional
    @Query("UPDATE RefreshToken rt SET rt.revoked = true WHERE rt.username = :username AND rt.deviceId = :deviceId")
    void revokeByUsernameAndDeviceId(String username, String deviceId);

    @Modifying
    @Transactional
    long deleteByExpiryDateBefore(Instant now);
}
