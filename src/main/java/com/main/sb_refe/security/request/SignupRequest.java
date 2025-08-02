package com.main.sb_refe.security.request;


import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Set;



@Data
@NoArgsConstructor
@AllArgsConstructor
public class SignupRequest {


    @NotBlank
    private String username;

    @NotBlank
    private String email;

    private Set<String> role;

    @NotBlank
    private String password;

    private String referralCode;

}
