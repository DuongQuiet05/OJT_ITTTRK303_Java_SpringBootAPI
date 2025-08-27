package com.ra.base_spring_boot.services;

import com.ra.base_spring_boot.dto.request.schedule.CreateScheduleRequest;
import com.ra.base_spring_boot.dto.response.ApiResponse;
import com.ra.base_spring_boot.dto.response.schedule.ScheduleResponseDTO;

import java.time.LocalDate;

public interface ScheduleService {
    ApiResponse<ScheduleResponseDTO> create(CreateScheduleRequest req);

    byte[] exportSchedulesExcel(LocalDate from, LocalDate to);
}
