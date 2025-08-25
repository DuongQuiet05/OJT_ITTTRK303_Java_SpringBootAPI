package com.ra.base_spring_boot.repository.bus;

import com.ra.base_spring_boot.model.entity.ids.CompanyStationId;
import com.ra.base_spring_boot.model.entity.weeks.CompanyStation;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BusCompanyStationRepo extends JpaRepository<CompanyStation, CompanyStationId> {
    boolean existsByCompany_IdAndStation_Id(Integer id, Integer id1);
}
