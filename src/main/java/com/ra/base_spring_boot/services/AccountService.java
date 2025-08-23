package com.ra.base_spring_boot.services;

import com.ra.base_spring_boot.dto.request.account.CreateAccountRequest;
import com.ra.base_spring_boot.dto.response.ApiResponse;
import com.ra.base_spring_boot.dto.response.account.DisplayAccountDTO;
import com.ra.base_spring_boot.dto.response.page.PaginationResponse;
import com.ra.base_spring_boot.model.enums.AccountStatus;
import com.ra.base_spring_boot.model.enums.RoleName;
import com.ra.base_spring_boot.security.principle.AccountPrincipal;

import java.util.List;

public interface AccountService {
    ApiResponse<DisplayAccountDTO> createAccount(CreateAccountRequest request);
    ApiResponse<DisplayAccountDTO> changeRole(Integer id, List<String> roleNames);

    ApiResponse<DisplayAccountDTO> updateStatus(Integer id, AccountStatus request, AccountPrincipal principal);

    ApiResponse<PaginationResponse<DisplayAccountDTO>> listUsers(int page, int size, String sort, String keyword);
}
