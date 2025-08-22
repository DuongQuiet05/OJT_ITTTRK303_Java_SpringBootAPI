package com.ra.base_spring_boot.services.impl;

import com.ra.base_spring_boot.dto.request.account.CreateAccountRequest;
import com.ra.base_spring_boot.dto.response.ApiResponse;
import com.ra.base_spring_boot.dto.response.account.DisplayAccountDTO;
import com.ra.base_spring_boot.exception.HttpBadRequest;
import com.ra.base_spring_boot.exception.HttpForbiden;
import com.ra.base_spring_boot.model.entity.Account;
import com.ra.base_spring_boot.model.entity.Role;
import com.ra.base_spring_boot.model.entity.ids.AccountRoleId;
import com.ra.base_spring_boot.model.entity.weeks.AccountRole;
import com.ra.base_spring_boot.model.enums.AccountStatus;
import com.ra.base_spring_boot.model.enums.RoleName;
import com.ra.base_spring_boot.repository.account.AccountRepo;
import com.ra.base_spring_boot.repository.account.AccountRoleRepo;
import com.ra.base_spring_boot.repository.account.RoleRepo;
import com.ra.base_spring_boot.security.principle.AccountPrincipal;
import com.ra.base_spring_boot.services.AccountService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AccountServiceImpl implements AccountService {
    private final AccountRepo accountRepo;
    private final PasswordEncoder passwordEncoder;
    private final RoleRepo roleRepo;
    private final AccountRoleRepo accountRoleRepo;

    @Override
    @Transactional
    public ApiResponse<DisplayAccountDTO> createAccount(CreateAccountRequest request) {
        validateNewAccount(request);

        Account acc = buildAccount(request);

        accountRepo.save(acc);

        return ApiResponse.success(toDisplayDTO(acc), "Account created successfully.");
    }


    @Override
    @Transactional
    public ApiResponse<DisplayAccountDTO> changeRole(Integer id, List<String> roleNames) {
        Account accountChangeRole = accountRepo.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Account not found."));

        boolean isTargetAdmin = accountChangeRole.getAccountRoles().stream()
                .anyMatch(ar -> ar.getRole().getRoleName() == RoleName.ROLE_ADMIN);
        if (isTargetAdmin) {
            throw new HttpForbiden("You do not have the authority to change the Admin's information!");
        }

        if (roleNames == null || roleNames.isEmpty()) {
            throw new HttpBadRequest("Please select at least one role");
        }

        Set<RoleName> allowed = Set.of(RoleName.ROLE_USER, RoleName.ROLE_MODERATOR);
        Set<Role> newRoles = new HashSet<>();

        for (String rn : roleNames) {
            RoleName roleName;
            try {
                roleName = RoleName.valueOf(rn);
            } catch (IllegalArgumentException e) {
                throw new HttpBadRequest("Invalid role: " + rn +
                        ". Allowed: " + allowed);
            }

            if (roleName == RoleName.ROLE_ADMIN) {
                throw new HttpBadRequest("You cannot assign admin role");
            }
            if (!allowed.contains(roleName)) {
                throw new HttpBadRequest("Role not allowed: " + rn);
            }

            Role roleEntity = roleRepo.findByRoleName(roleName)
                    .orElseThrow(() -> new NoSuchElementException("Role not found in DB: " + roleName));
            newRoles.add(roleEntity);
        }


        accountChangeRole.getAccountRoles().clear();

        for (Role role : newRoles) {
            AccountRole ar = new AccountRole();
            ar.setAccount(accountChangeRole);
            ar.setRole(role);
            ar.setId(new AccountRoleId(id, role.getId()));
            accountChangeRole.getAccountRoles().add(ar);
        }

        accountRepo.save(accountChangeRole);


        List<String> roleNamesRes = newRoles.stream()
                .map(r -> r.getRoleName().name())
                .toList();

        return ApiResponse.success(
                new DisplayAccountDTO(
                        accountChangeRole.getId(),
                        accountChangeRole.getFirstName() + " " + accountChangeRole.getLastName(),
                        accountChangeRole.getEmail(),
                        accountChangeRole.getPhone(),
                        accountChangeRole.getStatus(),
                        roleNamesRes
                ),
                "Successfully changed permissions."
        );

    }


    @Override
    public ApiResponse<DisplayAccountDTO> updateStatus(Integer id, AccountStatus request, AccountPrincipal principal) {
        if (Objects.equals(principal.getId(), id)) {
            throw new HttpBadRequest("Cannot change one's own state");
        }

        Account acc = accountRepo.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Account not found."));

        boolean isAdmin = acc.getAccountRoles().stream()
                .anyMatch(ar -> ar.getRole().getRoleName() == RoleName.ROLE_ADMIN);

        if (isAdmin) {
            throw new HttpBadRequest("Cannot change the status of ADMIN.");
        }

        if(acc.getStatus() == AccountStatus.ACTIVE && request == AccountStatus.ACTIVE) throw new HttpBadRequest("This account is not locked");

        if(acc.getStatus() == AccountStatus.BLOCKED && request == AccountStatus.BLOCKED) throw new HttpBadRequest("This account is locked");

        acc.setStatus(request);
        accountRepo.save(acc);

        DisplayAccountDTO dto = toDisplayDTO(acc);
        return ApiResponse.success(dto, "Status updated successfully.");
    }

    // helper -------------------------------------------------
    private Account buildAccount(CreateAccountRequest request) {
        Account acc = new Account();
        acc.setFirstName(request.getFirstName().trim());
        acc.setLastName(request.getLastName().trim());
        acc.setEmail(request.getEmail().trim().toLowerCase());
        acc.setPassword(passwordEncoder.encode(request.getPassword()));
        acc.setPhone(request.getPhone().trim());
        acc.setStatus(AccountStatus.ACTIVE);

        // convert String -> Enum -> Entity
        Set<AccountRole> roles = request.getRole().stream()
                .map(r -> {
                    RoleName roleName;
                    try {
                        roleName = RoleName.valueOf(r);
                    } catch (IllegalArgumentException e) {
                        throw new HttpBadRequest("Invalid role: " + r);
                    }

                    Role roleEntity = roleRepo.findByRoleName(roleName)
                            .orElseThrow(() -> new NoSuchElementException("Role does not exist: " + roleName));

                    AccountRole accountRole = new AccountRole();
                    accountRole.setAccount(acc);
                    accountRole.setRole(roleEntity);
                    accountRole.setId(new AccountRoleId(
                            acc.getId(), roleEntity.getId()
                    ));
                    return accountRole;
                })
                .collect(Collectors.toSet());

        acc.setAccountRoles(roles);

        return acc;
    }
    private DisplayAccountDTO toDisplayDTO(Account acc) {
        AccountPrincipal principal = new AccountPrincipal(acc);
        return new DisplayAccountDTO(
                acc.getId(),
                principal.getFullName(),
                acc.getEmail(),
                acc.getPhone(),
                acc.getStatus(),
                principal.getAuthorities().stream()
                        .map(GrantedAuthority::getAuthority)
                        .toList()
        );
    }
    private void validateNewAccount(CreateAccountRequest request) {
        if (accountRepo.existsByEmail(request.getEmail())) {
            throw new HttpBadRequest("Email already exists");
        }
        if (accountRepo.existsByPhone(request.getPhone())) {
            throw new HttpBadRequest("Phone number already exists");
        }

        validateRoles(request.getRole());
    }

    private void validateRoles (List<String> roles ){
        if (roles == null || roles.isEmpty()) {
            throw new HttpBadRequest("Please select at least one role");
        }

        Set<RoleName> allowedRoles = Set.of(RoleName.ROLE_USER, RoleName.ROLE_MODERATOR);
        for (String r : roles) {
            RoleName role;
            try {
                role = RoleName.valueOf(r); // convert String -> Enum
            } catch (IllegalArgumentException e) {
                throw new HttpBadRequest("Invalid role value: " + r +
                        ". Allowed: " + allowedRoles);
            }

            if (role == RoleName.ROLE_ADMIN) {
                throw new HttpBadRequest("You cannot assign admin role");
            }

            if (!allowedRoles.contains(role)) {
                throw new HttpBadRequest("Role not allowed: " + r);
            }
        }
    }

}
