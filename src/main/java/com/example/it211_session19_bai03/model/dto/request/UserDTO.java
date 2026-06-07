package com.example.it211_session19_bai03.model.dto.request;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import com.example.it211_session19_bai03.model.entity.Role;

import java.util.List;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class UserDTO {
    private String username;
    private String password;
    private String fullName;
    private Boolean gender;
    private String email;
    private String phone;
    private List<Role> roles;
}
