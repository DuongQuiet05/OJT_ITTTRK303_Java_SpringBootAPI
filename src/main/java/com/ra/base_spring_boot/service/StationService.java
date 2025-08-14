package com.ra.base_spring_boot.services;

import com.ra.base_spring_boot.dto.req.StationDto;
import com.ra.base_spring_boot.dto.resp.PaginationResponse;
import com.ra.base_spring_boot.model.entity.Station;
import org.springframework.data.domain.Page;

import java.util.List;

public interface StationService {
    Station findById(Long id);
    Station save(StationDto stationDto);
    Station update(Long id, StationDto stationDto);
    void delete(Long id);
    PaginationResponse<StationDto> findAllWithPagination(int page, int size, String name, String sortBy, String direction);
}
