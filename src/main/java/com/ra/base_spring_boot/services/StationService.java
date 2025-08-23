package com.ra.base_spring_boot.services;

import com.ra.base_spring_boot.dto.request.CreateStationRequest;
import com.ra.base_spring_boot.dto.request.UpdateStationRequest;
import com.ra.base_spring_boot.dto.response.ApiResponse;
import com.ra.base_spring_boot.dto.response.station.StationResponseDTO;

public interface StationService {
    ApiResponse<StationResponseDTO> createStation(CreateStationRequest stationDto);
    ApiResponse<StationResponseDTO> updateStation(Integer id, UpdateStationRequest dto);
}
