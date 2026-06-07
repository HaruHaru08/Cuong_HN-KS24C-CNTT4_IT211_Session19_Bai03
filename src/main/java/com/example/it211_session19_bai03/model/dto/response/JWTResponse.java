package com.example.it211_session19_bai03.model.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.security.core.GrantedAuthority;

import java.util.Collection;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class JWTResponse {
    private String username;
    private String fullName;
    private String email;
    private Collection<? extends GrantedAuthority> authorities;
    private Boolean enabled;
    private String token;
    private String refreshToken;
    private String deviceId;
}
