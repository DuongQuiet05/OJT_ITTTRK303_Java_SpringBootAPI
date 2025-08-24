package com.ra.base_spring_boot.services;

import com.ra.base_spring_boot.dto.request.bus.CreateBusRequest;
import com.ra.base_spring_boot.dto.response.ApiResponse;
import com.ra.base_spring_boot.dto.response.bus.BusResponseDTO;
import com.ra.base_spring_boot.model.enums.AutoGenerateSeats;

public interface BusService {
    ApiResponse<BusResponseDTO> createBus (CreateBusRequest request);
}
