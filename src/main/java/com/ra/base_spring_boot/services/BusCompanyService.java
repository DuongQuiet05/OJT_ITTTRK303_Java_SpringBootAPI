package com.ra.base_spring_boot.services;

import com.ra.base_spring_boot.dto.request.CreateBusCompanyRequest;
import com.ra.base_spring_boot.dto.response.ApiResponse;
import com.ra.base_spring_boot.dto.response.company.BusCompanyResponse;

public interface BusCompanyService {
    ApiResponse<BusCompanyResponse> createBusCompany(CreateBusCompanyRequest req);
}
