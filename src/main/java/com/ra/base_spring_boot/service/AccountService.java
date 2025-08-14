package com.ra.base_spring_boot.service;

import com.ra.base_spring_boot.dto.resp.ApiResponse;
import com.ra.base_spring_boot.dto.resp.account.DisplayAccountDTO;
import com.ra.base_spring_boot.dto.resp.page.PagedResultDTO;
import com.ra.base_spring_boot.dto.resquest.account.ChangeStatusRequest;
import com.ra.base_spring_boot.dto.resquest.account.CreateAccountRequest;
import com.ra.base_spring_boot.model.constants.AccountStatus;
import com.ra.base_spring_boot.model.constants.RoleName;
import com.ra.base_spring_boot.security.principle.AccountPrincipal;

import java.util.List;

public interface AccountService {
    ApiResponse<PagedResultDTO<DisplayAccountDTO>> listUsers(int page, int size,AccountPrincipal principal);
    ApiResponse<DisplayAccountDTO> createAccount(CreateAccountRequest request, AccountPrincipal principal);
    ApiResponse<DisplayAccountDTO> updateStatus(Integer id, AccountStatus request, AccountPrincipal principal);
    ApiResponse<DisplayAccountDTO> changeRole(Integer id, List<RoleName> roleNames, AccountPrincipal principal);
}
