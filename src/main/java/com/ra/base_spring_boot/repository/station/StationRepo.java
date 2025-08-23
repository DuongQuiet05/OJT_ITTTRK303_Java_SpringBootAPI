package com.ra.base_spring_boot.repository.station;

import com.ra.base_spring_boot.model.entity.Station;
import jakarta.validation.constraints.NotBlank;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface StationRepo extends JpaRepository<Station,Integer> {

    boolean existsByName(String name);

    boolean existsByNameAndIdNot( String name, Integer id);
}
