package com.ra.base_spring_boot.service;

import com.ra.base_spring_boot.dto.resp.ApiResponse;
import com.ra.base_spring_boot.dto.resp.account.DisplayAccountDTO;
import com.ra.base_spring_boot.dto.resp.page.PagedResultDTO;
import com.ra.base_spring_boot.dto.req.CreateAccountRequest;
import com.ra.base_spring_boot.model.constants.AccountStatus;
import com.ra.base_spring_boot.security.principle.AccountPrincipal;

public interface AccountService {
    ApiResponse<PagedResultDTO<DisplayAccountDTO>> listUsers(int page, int size,AccountPrincipal principal);
    ApiResponse<DisplayAccountDTO> createAccount(CreateAccountRequest request, AccountPrincipal principal);
    ApiResponse<DisplayAccountDTO> updateStatus(Integer id, AccountStatus request, AccountPrincipal principal);
}
