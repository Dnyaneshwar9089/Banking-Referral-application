package com.main.sb_refe.service;

import com.main.sb_refe.entites.UserDTO;
import com.main.sb_refe.entites.UserDashBordResponse;
import com.main.sb_refe.response.UserResponse;

import java.util.List;

public interface UserService {


    List<UserResponse> getAllUsers(Integer pageNumber, Integer pageSize, String sortUserBy, String sortOrder);

    List<UserResponse> getUserByName(String name);

    UserResponse getUserByUserId(Long userId);

    List<UserDTO> getUsersReferredBy(String referralCode);

    UserDashBordResponse userDashBoard(String name);

    UserDTO deleteUserAccount(Long userId);

    String transferCredits(Long senderId, Long receiverId, double amount);
}
