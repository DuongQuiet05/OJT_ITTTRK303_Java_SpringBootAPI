package com.ra.base_spring_boot.repository;

import com.ra.base_spring_boot.model.constants.RoleName;
import com.ra.base_spring_boot.model.entity.Account;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface AccountRepo extends JpaRepository<Account,Integer> {
    Optional<Account> findByUsername(String username);

    boolean existsByUsername(@NotBlank String username);

    boolean existsByEmail(@NotBlank @Email String email);

    boolean existsByPhone(@NotBlank String phone);

    List<Account> findByRole(RoleName role);

    List<Account> findByRoleNot(RoleName role);

    boolean existsByEmailAndIdNot(String email, Integer id);

    boolean existsByPhoneAndIdNot(String phone, Integer id);
    @Query("SELECT a FROM Account a JOIN a.roles r WHERE r.roleName = :roleName")
    List<Account> findByRoleName(@Param("roleName") RoleName roleName);

}
