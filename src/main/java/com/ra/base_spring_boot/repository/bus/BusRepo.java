package com.ra.base_spring_boot.repository.bus;

import com.ra.base_spring_boot.model.entity.Bus;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BusRepo extends JpaRepository<Bus,Integer> {
    boolean existsByLicensePlateIgnoreCase(String license);

    boolean existsByCompany_IdAndNameIgnoreCase(Integer id, String name);
}
