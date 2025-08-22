package com.ra.base_spring_boot.services;

import com.ra.base_spring_boot.dto.request.account.CreateAccountRequest;
import com.ra.base_spring_boot.dto.response.ApiResponse;
import com.ra.base_spring_boot.dto.response.account.DisplayAccountDTO;
import com.ra.base_spring_boot.security.principle.AccountPrincipal;

public interface AccountService {
    ApiResponse<DisplayAccountDTO> createAccount(CreateAccountRequest request);
}
