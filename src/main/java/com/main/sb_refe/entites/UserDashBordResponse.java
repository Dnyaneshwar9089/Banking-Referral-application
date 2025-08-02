package com.main.sb_refe.entites;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UserDashBordResponse {
    private String userName;
    private double credit;
    List<UserDTO> referredUsers;
}
