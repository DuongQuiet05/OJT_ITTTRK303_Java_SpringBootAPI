package com.ra.base_spring_boot.services;

import com.ra.base_spring_boot.dto.req.BusCompanyReq;
import com.ra.base_spring_boot.dto.resp.BusCompanyResp;
import com.ra.base_spring_boot.dto.resp.PaginationResponse;

import java.util.Optional;
import org.springframework.data.domain.Pageable;

public interface BusCompanyService {

    PaginationResponse<BusCompanyResp> getAll(String search, Pageable pageable);

    Optional<BusCompanyResp> getById(Integer id);

    BusCompanyResp create(BusCompanyReq req);

    Optional<BusCompanyResp> update(Integer id, BusCompanyReq req);

    boolean delete(Integer id);
}
