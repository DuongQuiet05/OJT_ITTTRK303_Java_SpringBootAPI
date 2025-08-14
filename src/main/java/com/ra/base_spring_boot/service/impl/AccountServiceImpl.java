package com.ra.base_spring_boot.service.impl;


import com.ra.base_spring_boot.dto.resp.ApiResponse;
import com.ra.base_spring_boot.dto.resp.account.DisplayAccountDTO;
import com.ra.base_spring_boot.dto.resp.page.PagedResultDTO;
import com.ra.base_spring_boot.dto.resp.page.PaginationDTO;
import com.ra.base_spring_boot.dto.resquest.account.CreateAccountRequest;
import com.ra.base_spring_boot.exception.HttpBadRequest;
import com.ra.base_spring_boot.exception.HttpForbiden;
import com.ra.base_spring_boot.model.constants.AccountStatus;
import com.ra.base_spring_boot.model.constants.RoleName;
import com.ra.base_spring_boot.model.entity.Account;
import com.ra.base_spring_boot.model.entity.Role;
import com.ra.base_spring_boot.model.entity.ids.AccountRoleId;
import com.ra.base_spring_boot.model.entity.weeks.AccountRole;
import com.ra.base_spring_boot.repository.AccountRepo;
import com.ra.base_spring_boot.repository.RoleRepo;
import com.ra.base_spring_boot.security.principle.AccountPrincipal;
import com.ra.base_spring_boot.service.AccountService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.apache.coyote.BadRequestException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AccountServiceImpl implements AccountService {

    private final AccountRepo accountRepo;
    private final RoleRepo roleRepo;
    private final PasswordEncoder passwordEncoder;

    @Override
    public ApiResponse<PagedResultDTO<DisplayAccountDTO>> listUsers(int page, int size,AccountPrincipal principal) {
        if (principal.getAccount().getAccountRoles()
                .stream()
                .noneMatch(r -> r.getRole().getRoleName() == RoleName.ROLE_ADMIN)) {
            throw new HttpForbiden("Bạn không có quyền xem danh sách người dùng!");
        }

        Pageable pageable = PageRequest.of(page, size);
        Page<Account> userPage = accountRepo.findAll(pageable);
        List<DisplayAccountDTO> userDTOs = userPage.getContent().stream()
                .map(this::toDisplayDTO)
                .toList();

        PaginationDTO pagination = PaginationDTO.builder()
                .currentPage(page)
                .pageSize(size)
                .totalPages(userPage.getTotalPages())
                .totalItems(userPage.getTotalElements())
                .build();

        PagedResultDTO<DisplayAccountDTO> result = PagedResultDTO.<DisplayAccountDTO>builder()
                .items(userDTOs)
                .pagination(pagination)
                .build();

        return ApiResponse.success(result, "Danh sách người dùng");
    }


    @Override
    @Transactional
    public ApiResponse<DisplayAccountDTO> createAccount(CreateAccountRequest request, AccountPrincipal principal) {
        boolean isAdmin = principal.getAccount().getAccountRoles().stream()
                .anyMatch(r -> r.getRole().getRoleName() == RoleName.ROLE_ADMIN);

        if (!isAdmin) {
            throw new RuntimeException("Bạn không có quyền tạo tài khoản!");
        }

        if (accountRepo.existsByEmail(request.getEmail())) {
            throw new HttpBadRequest("Email already exists");
        }
        if (accountRepo.existsByPhone(request.getPhone())) {
            throw new HttpBadRequest("Phone number already exists");
        }
        Account acc = new Account();
        acc.setFirstName(request.getFirstName());
        acc.setLastName(request.getLastName());
        acc.setEmail(request.getEmail());
        acc.setPassword(passwordEncoder.encode(request.getPassword()));
        acc.setPhone(request.getPhone());
        acc.setStatus(AccountStatus.ACTIVE);

        accountRepo.save(acc);

        Set<AccountRole> roles = request.getRole().stream()
                .map(roleName -> {
                    Role roleEntity = roleRepo.findByRoleName(roleName)
                            .orElseThrow(() -> new RuntimeException("Role không tồn tại: " + roleName));

                    AccountRole accountRole = new AccountRole();
                    accountRole.setAccount(acc);
                    accountRole.setRole(roleEntity);
                    accountRole.setId(new AccountRoleId(acc.getId(), roleEntity.getId()));
                    return accountRole;
                })
                .collect(Collectors.toSet());

        acc.setAccountRoles(roles);

        accountRepo.save(acc);

        return ApiResponse.success(toDisplayDTO(acc), "Tạo tài khoản thành công");
    }



    @Override
    public ApiResponse<DisplayAccountDTO> updateStatus(Integer id, AccountStatus request, AccountPrincipal principal) {
        if (Objects.equals(principal.getId(), id)) {
            throw new RuntimeException("Không thể thay đổi trạng thái của bản thân");
        }

        Account acc = accountRepo.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Không tìm thấy tài khoản"));

        boolean isAdmin = acc.getAccountRoles().stream()
                .anyMatch(ar -> ar.getRole().getRoleName() == RoleName.ROLE_ADMIN);

        if (isAdmin) {
            throw new RuntimeException("Không thể thay đổi trạng thái của ADMIN!");
        }

        acc.setStatus(request);
        accountRepo.save(acc);

        DisplayAccountDTO dto = toDisplayDTO(acc);
        return ApiResponse.success(dto, "Cập nhật trạng thái thành công");
    }

    @Override
    @Transactional
    public ApiResponse<DisplayAccountDTO> changeRole(Integer id, List<RoleName> roleNames, AccountPrincipal principal) {
        if (principal.getAccount().getAccountRoles()
                .stream()
                .noneMatch(r -> r.getRole().getRoleName() == RoleName.ROLE_ADMIN)) {
            throw new HttpForbiden("Bạn không có quyền thay đổi role của người dùng!");
        }

        Account accountChangeRole = accountRepo.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Không tìm thấy tài khoản"));

        List<Role> roles = roleNames.stream()
                .map(r -> roleRepo.findByRoleName(r)
                        .orElseThrow(() -> new NoSuchElementException("Role không tồn tại: " + r)))
                .collect(Collectors.toList());

        accountChangeRole.getAccountRoles().removeIf(ar -> !roles.contains(ar.getRole()));

        for (Role role : roles) {
            boolean exists = accountChangeRole.getAccountRoles().stream()
                    .anyMatch(ar -> ar.getRole().equals(role));
            if (!exists) {
                AccountRole ar = new AccountRole();
                ar.setAccount(accountChangeRole);
                ar.setRole(role);
                ar.setId(new AccountRoleId(accountChangeRole.getId(), role.getId()));
                accountChangeRole.getAccountRoles().add(ar);
            }
        }

        accountRepo.save(accountChangeRole);

        return ApiResponse.success(toDisplayDTO(accountChangeRole), "Thay đổi quyền thành công");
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
}


