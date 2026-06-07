package com.example.it211_session19_bai03.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.example.it211_session19_bai03.model.dto.request.RefreshTokenRequest;
import com.example.it211_session19_bai03.model.dto.response.JWTResponse;
import com.example.it211_session19_bai03.model.entity.RefreshToken;
import com.example.it211_session19_bai03.repository.RefreshTokenRepository;
import com.example.it211_session19_bai03.security.jwt.JWTProvider;
import com.example.it211_session19_bai03.security.principal.CustomUserDetails;
import com.example.it211_session19_bai03.service.RefreshTokenService;

import java.time.Instant;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class RefreshTokenServiceImpl implements RefreshTokenService {
    private final RefreshTokenRepository refreshTokenRepository;
    private final JWTProvider jwtProvider;
    private final UserDetailsService userDetailsService;

    @Value("${jwt-refresh-expired}")
    private Long jwtRefreshExpired;

    @Override
    public RefreshToken createRefreshToken(String username, String deviceId) {
        RefreshToken refreshToken = new RefreshToken();
        refreshToken.setUsername(username);
        refreshToken.setToken(UUID.randomUUID().toString());
        refreshToken.setDeviceId(deviceId);
        refreshToken.setExpiryDate(Instant.now().plusMillis(jwtRefreshExpired));
        refreshToken.setRevoked(false);
        return refreshTokenRepository.save(refreshToken);
    }

    @Override
    public RefreshToken verifyExpiration(RefreshToken token) {
        if (token.getExpiryDate().compareTo(Instant.now()) < 0) {
            token.setRevoked(true);
            refreshTokenRepository.save(token);
            throw new RuntimeException("Refresh token da het han");
        }
        if (token.isRevoked()) {
            throw new RuntimeException("Refresh token da bi thu hoi");
        }
        return token;
    }

    @Override
    public JWTResponse refreshToken(RefreshTokenRequest req) {
        String tokenStr = req.getRefreshToken();
        RefreshToken refreshToken = refreshTokenRepository.findByToken(tokenStr)
                .orElseThrow(() -> new RuntimeException("Token khong ton tai"));

        verifyExpiration(refreshToken);

        String newAccessToken = jwtProvider.generateToken(refreshToken.getUsername());
        CustomUserDetails userDetails = (CustomUserDetails) userDetailsService
                .loadUserByUsername(refreshToken.getUsername());

        return JWTResponse.builder()
                .username(userDetails.getUsername())
                .fullName(userDetails.getFullName())
                .email(userDetails.getEmail())
                .authorities(userDetails.getAuthorities())
                .enabled(userDetails.getEnabled())
                .token(newAccessToken)
                .refreshToken(refreshToken.getToken())
                .deviceId(refreshToken.getDeviceId())
                .build();
    }

    @Override
    @Transactional
    public void revokeTokenByDeviceId(String username, String deviceId) {
        refreshTokenRepository.revokeByUsernameAndDeviceId(username, deviceId);
    }

    @Override
    @Transactional
    public void revokeAllTokens(String username) {
        refreshTokenRepository.revokeAllByUsername(username);
    }
}
