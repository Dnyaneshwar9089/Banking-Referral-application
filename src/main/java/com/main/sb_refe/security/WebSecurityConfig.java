package com.main.sb_refe.security;

import com.main.sb_refe.config.AppRole;
import com.main.sb_refe.entites.Role;
import com.main.sb_refe.entites.User;
import com.main.sb_refe.repository.RoleRepository;
import com.main.sb_refe.repository.UserRepository;
import com.main.sb_refe.security.jwt.AuthEntryPointJwt;
import com.main.sb_refe.security.jwt.AuthJwtFilter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import java.util.Set;

@Configuration
@EnableWebSecurity
public class WebSecurityConfig {

    @Autowired
    private UserDetailsService userDetailsService;

    @Autowired
    private AuthJwtFilter authJwtFilter;


    @Autowired
    private AuthEntryPointJwt unauthorizedHandler;

    @Bean
    public AuthJwtFilter authJwtTokenFilter(){
        return new AuthJwtFilter();
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    @Bean
    public DaoAuthenticationProvider authenticationProvider(){
        DaoAuthenticationProvider authenticationProvider=new DaoAuthenticationProvider();
        authenticationProvider.setUserDetailsService(userDetailsService);
        authenticationProvider.setPasswordEncoder(passwordEncoder());
        return authenticationProvider;
    }



    @Bean
    public PasswordEncoder passwordEncoder(){
        return new BCryptPasswordEncoder();
    }

    @Bean
   public SecurityFilterChain defaultSecurityFilterChain(HttpSecurity http) throws Exception {
        http.
                csrf(csrf->csrf.disable())
                .exceptionHandling(exception->exception.authenticationEntryPoint(unauthorizedHandler))
                .sessionManagement(session
                ->session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests((requests) ->
                requests.requestMatchers("/api/auth/**").permitAll()
                        .anyRequest().authenticated());

        http.authenticationProvider(authenticationProvider());
        http.addFilterBefore(authJwtTokenFilter(),UsernamePasswordAuthenticationFilter.class);
        http.headers(header->header.frameOptions(
                frameOption ->frameOption.sameOrigin()
        ));
        return http.build();
    }

    @Bean
    public CommandLineRunner initData(RoleRepository roleRepository, UserRepository userRepository, PasswordEncoder passwordEncoder){
        return args -> {
            Role userRole=roleRepository.findByRoleName(AppRole.ROLE_USER)
                    .orElseGet(()->{
                        Role newUserRole=new Role(AppRole.ROLE_USER);
                        return roleRepository.save(newUserRole);
                    });
            Role sellerRole=roleRepository.findByRoleName(AppRole.ROLE_SELLER)
                    .orElseGet(()->{
                        Role newUserRole=new Role(AppRole.ROLE_SELLER);
                        return roleRepository.save(newUserRole);
                    });

            Role adminRole=roleRepository.findByRoleName(AppRole.ROLE_ADMIN)
                    .orElseGet(()->{
                        Role newUserRole=new Role(AppRole.ROLE_ADMIN);
                        return roleRepository.save(newUserRole);
                    });

            Set<Role> userRoles=Set.of(userRole);
            Set<Role> sellerRoles=Set.of(sellerRole);
            Set<Role> adminRoles=Set.of(adminRole);

            if(!userRepository.existsByUserName("user1")){
                User user1=new User("user1","user1@exaple.com",passwordEncoder.encode("password1"));
                userRepository.save(user1);
            }

            if(!userRepository.existsByUserName("seller1")){
                User seller1=new User("seller1","seller1@exaple.com",passwordEncoder.encode("password2"));
                userRepository.save(seller1);
            }

            if(!userRepository.existsByUserName("admin1")){
                User admin1=new User("admin1","admin1@exaple.com",passwordEncoder.encode("password1"));
                userRepository.save(admin1);
            }

            userRepository.findByUserName("user1").ifPresent(user->{
                user.setRoles(userRoles);
                userRepository.save(user);
            });

            userRepository.findByUserName("seller1").ifPresent(seller->{
                seller.setRoles(sellerRoles);
                userRepository.save(seller);
            });

            userRepository.findByUserName("admin1").ifPresent(admin->{
                admin.setRoles(adminRoles);
                userRepository.save(admin);
            });

        };
    }
}
