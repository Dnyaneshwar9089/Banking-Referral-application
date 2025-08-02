package com.main.sb_refe.response;

import com.main.sb_refe.entites.User;
import com.main.sb_refe.entites.UserDTO;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UserResponse {
    private Long userId;
    private String userName;
    private String email;
    private String referralCode;
    private UserDTO referredBy;
    private double credit;

    public UserResponse(Long userId, String userName, String email, String referralCode, UserDTO referredBy, double credit) {
        this.userId = userId;
        this.userName = userName;
        this.email = email;
        this.referralCode = referralCode;
        this.referredBy = referredBy;
        this.credit = credit;
    }

    private Integer pageNumber;
    private Integer size;
    private Long totalElement;
    private Integer totalPages;
    private boolean lastPage;
}
