package com.example.it211_session19_bai03.service;

import com.example.it211_session19_bai03.model.dto.request.UserDTO;
import com.example.it211_session19_bai03.model.dto.request.UserLogin;
import com.example.it211_session19_bai03.model.dto.response.JWTResponse;
import com.example.it211_session19_bai03.model.entity.Users;

import java.util.List;

public interface UserService {
    Users registerUser(UserDTO userDTO);
    JWTResponse login(UserLogin userLogin);
    List<Users> getUsers();
}
