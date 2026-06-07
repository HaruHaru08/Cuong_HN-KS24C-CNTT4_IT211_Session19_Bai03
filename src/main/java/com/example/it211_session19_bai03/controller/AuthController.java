package com.example.it211_session19_bai03.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import com.example.it211_session19_bai03.model.dto.request.LogoutRequest;
import com.example.it211_session19_bai03.model.dto.request.RefreshTokenRequest;
import com.example.it211_session19_bai03.model.dto.request.UserDTO;
import com.example.it211_session19_bai03.model.dto.request.UserLogin;
import com.example.it211_session19_bai03.model.dto.response.ApiDataResponse;
import com.example.it211_session19_bai03.model.dto.response.JWTResponse;
import com.example.it211_session19_bai03.model.entity.Users;
import com.example.it211_session19_bai03.security.principal.CustomUserDetails;
import com.example.it211_session19_bai03.service.RefreshTokenService;
import com.example.it211_session19_bai03.service.UserService;

import java.util.List;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {
    private final UserService userService;
    private final RefreshTokenService refreshTokenService;

    @PostMapping("/register")
    public ResponseEntity<ApiDataResponse> registerUser(@RequestBody UserDTO userDTO) {
        return new ResponseEntity<>(new ApiDataResponse(
                true,
                "Dang ky tai khoan thanh cong",
                userService.registerUser(userDTO),
                null,
                HttpStatus.CREATED
        ), HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<ApiDataResponse<List<Users>>> getUsers() {
        return new ResponseEntity<>(new ApiDataResponse<>(
                true,
                "Lay danh sach tai khoan thanh cong",
                userService.getUsers(),
                null,
                HttpStatus.OK
        ), HttpStatus.OK);
    }

    @PostMapping("/login")
    public ResponseEntity<ApiDataResponse<JWTResponse>> login(@RequestBody UserLogin userLogin) {
        return new ResponseEntity<>(new ApiDataResponse<>(
                true,
                "Dang nhap thanh cong",
                userService.login(userLogin),
                null,
                HttpStatus.OK
        ), HttpStatus.OK);
    }

    @PostMapping("/refresh-token")
    public ResponseEntity<ApiDataResponse<JWTResponse>> refreshToken(@RequestBody RefreshTokenRequest req) {
        return new ResponseEntity<>(new ApiDataResponse<>(
                true,
                "Cap lai access token thanh cong",
                refreshTokenService.refreshToken(req),
                null,
                HttpStatus.OK
        ), HttpStatus.OK);
    }

    @PostMapping("/logout")
    public ResponseEntity<ApiDataResponse<String>> logout(@RequestBody LogoutRequest request) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();

        refreshTokenService.revokeTokenByDeviceId(
                userDetails.getUsername(), request.getDeviceId());

        return new ResponseEntity<>(new ApiDataResponse<>(
                true,
                "Dang xuat khoi thiet bi thanh cong",
                null,
                null,
                HttpStatus.OK
        ), HttpStatus.OK);
    }

    @PostMapping("/logoutAllDevices")
    public ResponseEntity<ApiDataResponse<String>> logoutAllDevices() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();

        refreshTokenService.revokeAllTokens(userDetails.getUsername());

        return new ResponseEntity<>(new ApiDataResponse<>(
                true,
                "Da dang xuat tat ca thiet bi thanh cong",
                null,
                null,
                HttpStatus.OK
        ), HttpStatus.OK);
    }
}
