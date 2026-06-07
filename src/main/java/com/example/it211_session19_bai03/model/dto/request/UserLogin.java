package com.example.it211_session19_bai03.model.dto.request;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class UserLogin {
    private String username;
    private String password;
    private String deviceId;
}
