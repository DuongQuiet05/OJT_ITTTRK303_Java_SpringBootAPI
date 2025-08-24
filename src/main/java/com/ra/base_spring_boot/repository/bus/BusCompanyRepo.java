package com.ra.base_spring_boot.repository.bus;

import com.ra.base_spring_boot.model.entity.BusCompany;
import com.ra.base_spring_boot.model.enums.BusCompanyStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BusCompanyRepo extends JpaRepository<BusCompany,Integer> {
    boolean existsByCompanyName(String companyName);

    boolean existsByCompanyNameAndIdNot(String newName, Integer id);

    Page<BusCompany> findByStatus(BusCompanyStatus status, Pageable pageable);

    Page<BusCompany> findByCompanyNameContainingIgnoreCase(String keyword, Pageable pageable);

    Page<BusCompany> findByCompanyNameContainingIgnoreCaseAndStatus(String keyword, BusCompanyStatus status, Pageable pageable);

}
