package com.main.sb_refe.controller;

import com.main.sb_refe.config.AppRole;
import com.main.sb_refe.entites.Role;
import com.main.sb_refe.entites.User;
import com.main.sb_refe.exception.ResourceNotFoundException;
import com.main.sb_refe.repository.RoleRepository;
import com.main.sb_refe.repository.UserRepository;
import com.main.sb_refe.security.jwt.JwtUtil;
import com.main.sb_refe.security.request.LoginRequest;
import com.main.sb_refe.security.request.SignupRequest;
import com.main.sb_refe.security.response.MessageResponse;
import com.main.sb_refe.security.response.UserInfoResponse;
import com.main.sb_refe.security.services.UserDetailsImpl;
import com.main.sb_refe.service.EmailService;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.*;
import java.util.stream.Collectors;



@Slf4j
@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private static final int REFERRAL_REWARD = 100;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private EmailService emailService;

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder encoder;

    @Autowired
    private RoleRepository roleRepository;

    @PostMapping("/signin")
    public ResponseEntity<?> authenticateUser(@RequestBody LoginRequest loginRequest) {
        Authentication authentication;
        try {
            authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(loginRequest.getUsername(), loginRequest.getPassword())
            );

        } catch (AuthenticationException exception) {
            Map<String, Object> map = new HashMap<>();
            map.put("message", "User not Found");
            map.put("status", false);

            return new ResponseEntity<Object>(map, HttpStatus.NOT_FOUND);

        }

        SecurityContextHolder.getContext().setAuthentication(authentication);

        UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();

        ResponseCookie jwtCookies = jwtUtil.generateJwtCookie(userDetails);
        log.info("generate jwt token from username {}",jwtCookies);

        List<String> roles = userDetails.getAuthorities().stream()
                .map(item -> item.getAuthority())
                .collect(Collectors.toList());
        UserInfoResponse loginResponse = new UserInfoResponse(
                userDetails.getId(),
                userDetails.getUsername()
                , roles
                , jwtCookies.toString()
        );

        emailService.sendSimpleEMail(
              "rasal9089@gmail.com",
                "Welcome To Desi Bank !!!",
                "Thank you for signing up. Your referral code is:" + "c7e4242f"
        );
        log.info("mail send ");

        return ResponseEntity.ok().header(HttpHeaders.SET_COOKIE,
                        jwtCookies.toString())
                .body(loginResponse);
    }

    @Transactional
    @PostMapping("/signup")
    public ResponseEntity<?> registerUser(@Valid @RequestBody SignupRequest signupRequest){

        if(userRepository.existsByUserName(signupRequest.getUsername()))
            return ResponseEntity.badRequest().body(new MessageResponse("username already taken "));

        if(userRepository.existsByEmail(signupRequest.getEmail()))
            return ResponseEntity.badRequest().body(new MessageResponse("email already taken "));


        User user=new User(
                signupRequest.getUsername(),
                signupRequest.getEmail(),
                encoder.encode(signupRequest.getPassword())
        );

        user.setReferralCode(generateUniqueReferralCode());

        //referral logic
        if (signupRequest.getReferralCode() != null) {
            userRepository.findByReferralCode(signupRequest.getReferralCode())
                    .ifPresent(referrer -> {
                        user.setReferredBy(referrer);
                        referrer.setCredit(referrer.getCredit() + REFERRAL_REWARD);

                        userRepository.save(referrer);
                    });
        }

            Set<String> strRole=signupRequest.getRole();
          Set<Role>roles=new HashSet<>();

        if(strRole!=null){
            strRole.forEach(role->{
                switch (role){
                    case "admin":
                        Role adminRole=roleRepository.findByRoleName(AppRole.ROLE_ADMIN)
                                .orElseThrow(()->new RuntimeException("error : Role is not found"));
                        roles.add(adminRole);
                        break;
                    case "seller":
                        Role sellerRole=roleRepository.findByRoleName(AppRole.ROLE_SELLER)
                                .orElseThrow(()->new RuntimeException("error : Role is not found"));
                        roles.add(sellerRole);
                        break;
                    default:
                        Role userRole=roleRepository.findByRoleName(AppRole.ROLE_USER)
                                .orElseThrow(()->new RuntimeException("error : Role is not found"));
                        roles.add(userRole);
                }
            });
        }else{
            try {
                Role userRole=roleRepository.findByRoleName(AppRole.ROLE_USER)
                        .orElseThrow(()->new RuntimeException("error : Role is not found"));
                roles.add(userRole);

            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }

        user.setRoles(roles);
        userRepository.save(user);

        emailService.sendSimpleEMail(
                signupRequest.getEmail(),
                "Welcome To Desi Bank !!!",
                "Thank you for signing up. Your referral code is: " + signupRequest.getReferralCode()
        );
        return new ResponseEntity<>(new MessageResponse(user.getUserName() + " Register successfully"),HttpStatus.CREATED);
    }


    private String generateUniqueReferralCode() {
        String code;
        do {
            code = UUID.randomUUID().toString().substring(0, 8);
        } while (userRepository.existsByReferralCode(code));
        return code;
    }

    @PostMapping("/sign-out")
    public ResponseEntity<?> singOutUser(){
        ResponseCookie cookie=jwtUtil.getCleanCookie();
        return ResponseEntity.ok().header(HttpHeaders.SET_COOKIE,
                        cookie.toString())
                .body(new MessageResponse("You've been signed out!"));
    }
}