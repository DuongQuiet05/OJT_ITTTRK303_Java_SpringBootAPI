package com.ra.base_spring_boot.repository;

import com.ra.base_spring_boot.model.constants.BusCompanyStatus;
import com.ra.base_spring_boot.model.entity.BusCompany;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BusCompanyRepository extends JpaRepository<BusCompany, Integer> {
    Page<BusCompany> findByStatusAndCompanyNameContainingIgnoreCase(BusCompanyStatus status, String name, Pageable pageable);
    Page<BusCompany> findByStatus(BusCompanyStatus status, Pageable pageable);
}
