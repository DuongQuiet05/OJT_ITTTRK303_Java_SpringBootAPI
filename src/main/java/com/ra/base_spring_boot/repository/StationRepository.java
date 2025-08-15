package com.ra.base_spring_boot.repository;

import com.ra.base_spring_boot.dto.req.StationDto;
import com.ra.base_spring_boot.model.entity.Station;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
//comment
@Repository
public interface StationRepository extends JpaRepository<Station, Long> {
    boolean existsByName(String name);
    Page<Station> getStationsByNameContainingIgnoreCase(String name, Pageable pageable);
}
