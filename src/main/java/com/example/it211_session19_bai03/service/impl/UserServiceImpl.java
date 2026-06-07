package com.example.it211_session19_bai03.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import com.example.it211_session19_bai03.model.dto.request.UserDTO;
import com.example.it211_session19_bai03.model.dto.request.UserLogin;
import com.example.it211_session19_bai03.model.dto.response.JWTResponse;
import com.example.it211_session19_bai03.model.entity.RefreshToken;
import com.example.it211_session19_bai03.model.entity.Users;
import com.example.it211_session19_bai03.repository.UserRepository;
import com.example.it211_session19_bai03.security.jwt.JWTProvider;
import com.example.it211_session19_bai03.security.principal.CustomUserDetails;
import com.example.it211_session19_bai03.service.RefreshTokenService;
import com.example.it211_session19_bai03.service.UserService;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JWTProvider jwtProvider;
    private final RefreshTokenService refreshTokenService;

    @Override
    public Users registerUser(UserDTO userDTO) {
        Users users = Users.builder()
                .username(userDTO.getUsername())
                .password(passwordEncoder.encode(userDTO.getPassword()))
                .fullName(userDTO.getFullName())
                .gender(userDTO.getGender())
                .email(userDTO.getEmail())
                .phone(userDTO.getPhone())
                .enabled(true)
                .roles(userDTO.getRoles())
                .build();
        return userRepository.save(users);
    }

    @Override
    public JWTResponse login(UserLogin userLogin) {
        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            userLogin.getUsername(), userLogin.getPassword()));
            CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();

            String token = jwtProvider.generateToken(userDetails.getUsername());

            String deviceId = userLogin.getDeviceId();
            if (deviceId == null || deviceId.isBlank()) {
                deviceId = UUID.randomUUID().toString();
            }

            RefreshToken refreshToken = refreshTokenService.createRefreshToken(
                    userDetails.getUsername(), deviceId);

            return JWTResponse.builder()
                    .username(userDetails.getUsername())
                    .fullName(userDetails.getFullName())
                    .email(userDetails.getEmail())
                    .authorities(userDetails.getAuthorities())
                    .enabled(userDetails.getEnabled())
                    .token(token)
                    .refreshToken(refreshToken.getToken())
                    .deviceId(deviceId)
                    .build();
        } catch (AuthenticationException e) {
            throw new RuntimeException("Sai username hoac password", e);
        }
    }

    @Override
    public List<Users> getUsers() {
        return userRepository.findAll();
    }
}
