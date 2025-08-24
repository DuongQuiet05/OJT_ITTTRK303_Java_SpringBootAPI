package com.ra.base_spring_boot.services;

import com.ra.base_spring_boot.dto.request.company.CreateBusCompanyRequest;
import com.ra.base_spring_boot.dto.request.company.UpdateBusCompanyRequest;
import com.ra.base_spring_boot.dto.response.ApiResponse;
import com.ra.base_spring_boot.dto.response.bus.BusCompanyResponseDTO;

public interface BusCompanyService {
    ApiResponse<BusCompanyResponseDTO> createBusCompany(CreateBusCompanyRequest req);

    ApiResponse<BusCompanyResponseDTO> updateBusCompany(Integer id, UpdateBusCompanyRequest req);
}
