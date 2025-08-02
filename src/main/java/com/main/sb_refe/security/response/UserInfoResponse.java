package com.main.sb_refe.security.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UserInfoResponse {
    private Long id;
    private String jwtToken;
    private String username;
    private List<String> role;

    public UserInfoResponse(Long id, String username, List<String> role,String jwtToken) {
        this.id = id;
        this.jwtToken = jwtToken;
        this.username = username;
        this.role = role;
    }
}
