package com.ra.base_spring_boot.services;

import com.ra.base_spring_boot.dto.req.BusCompanyReq;
import com.ra.base_spring_boot.dto.resp.BusCompanyResp;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Optional;

public interface BusCompanyService {

    Page<BusCompanyResp> getAll(String search, Pageable pageable);

    Optional<BusCompanyResp> getById(Integer id);

    BusCompanyResp create(BusCompanyReq req);

    Optional<BusCompanyResp> update(Integer id, BusCompanyReq req);

    boolean delete(Integer id);
}
