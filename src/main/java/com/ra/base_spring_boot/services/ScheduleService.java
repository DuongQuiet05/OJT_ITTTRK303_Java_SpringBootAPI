package com.ra.base_spring_boot.services;

import com.ra.base_spring_boot.dto.req.ScheduleRequestDTO;
import com.ra.base_spring_boot.dto.resp.PaginationResponse;
import com.ra.base_spring_boot.dto.resp.ScheduleResponseDTO;
import org.springframework.data.domain.Pageable;

public interface ScheduleService {
    PaginationResponse<ScheduleResponseDTO> getAllSchedules(String search, Pageable pageable);
    ScheduleResponseDTO createSchedule(ScheduleRequestDTO dto);
    ScheduleResponseDTO updateSchedule(Integer id, ScheduleRequestDTO dto);
    ScheduleResponseDTO getScheduleById(Integer id);
    void deleteSchedule(Integer id);

}