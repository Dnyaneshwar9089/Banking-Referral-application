package com.main.sb_refe.repository;

import com.main.sb_refe.config.AppRole;
import com.main.sb_refe.entites.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface RoleRepository extends JpaRepository<Role,Integer> {


    Optional<Role> findByRoleName(AppRole appRole);
}
