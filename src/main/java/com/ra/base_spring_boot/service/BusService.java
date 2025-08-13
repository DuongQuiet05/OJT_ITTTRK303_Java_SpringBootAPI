package com.ra.base_spring_boot.service;

import com.ra.base_spring_boot.dto.req.BusCreateRequest;
import com.ra.base_spring_boot.dto.req.BusUpdateRequest;
import com.ra.base_spring_boot.dto.resp.BusDTO;
import com.ra.base_spring_boot.dto.resp.PaginationResponse;
import org.springframework.data.domain.Pageable;

public interface BusService {
    PaginationResponse<BusDTO> getAll(String search, Pageable pageable);
    BusDTO create(BusCreateRequest request);
    BusDTO update(Long id, BusUpdateRequest request);
    void softDelete(Long id);
    BusDTO getById(Long id);
}

