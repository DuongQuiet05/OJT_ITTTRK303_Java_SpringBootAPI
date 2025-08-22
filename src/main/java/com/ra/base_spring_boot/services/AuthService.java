package com.ra.base_spring_boot.services;


import com.ra.base_spring_boot.dto.request.auth.LoginRequest;
import com.ra.base_spring_boot.dto.request.auth.RegisterRequest;
import com.ra.base_spring_boot.dto.response.ApiResponse;
import com.ra.base_spring_boot.dto.response.account.DisplayAccountDTO;
import com.ra.base_spring_boot.model.entity.Account;

import java.util.Map;

public interface AuthService {
    ApiResponse<DisplayAccountDTO> register(RegisterRequest request);
    ApiResponse<Map<String, String>> login(LoginRequest request);
    ApiResponse<String> logout(String token);

    ApiResponse<Object> sendResetPasswordToken(String email);
    ApiResponse<Object> resetPassword(String token, String newPassword);

    ApiResponse<Object> activateAccount(String email, String otp);
}
