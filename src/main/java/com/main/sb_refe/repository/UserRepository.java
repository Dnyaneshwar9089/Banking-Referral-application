package com.main.sb_refe.repository;

import com.main.sb_refe.entites.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User,Long> {
    Optional<User> findByReferralCode(String referralCode);

    Optional<User> findByUserName(String username);

    boolean existsByUserName(String user1);

    boolean existsByReferralCode(String code);

    boolean existsByEmail(String email);

    List<User> findByUserNameContainingIgnoreCase(String name);


    List<User> findAllByReferredBy_ReferralCode(String referralCode);
}
