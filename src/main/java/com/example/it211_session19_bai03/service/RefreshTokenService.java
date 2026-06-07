package com.example.it211_session19_bai03.service;

import com.example.it211_session19_bai03.model.dto.request.RefreshTokenRequest;
import com.example.it211_session19_bai03.model.dto.response.JWTResponse;
import com.example.it211_session19_bai03.model.entity.RefreshToken;

public interface RefreshTokenService {
    RefreshToken createRefreshToken(String username, String deviceId);
    RefreshToken verifyExpiration(RefreshToken token);
    JWTResponse refreshToken(RefreshTokenRequest req);
    void revokeTokenByDeviceId(String username, String deviceId);
    void revokeAllTokens(String username);
}
