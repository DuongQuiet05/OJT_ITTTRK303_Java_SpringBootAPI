package com.ra.base_spring_boot.repository.company;

import com.ra.base_spring_boot.model.entity.BusCompany;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BusCompanyRepo extends JpaRepository<BusCompany,Integer> {
    boolean existsByCompanyName(String companyName);

    boolean existsByCompanyNameAndIdNot(String newName, Integer id);
}
