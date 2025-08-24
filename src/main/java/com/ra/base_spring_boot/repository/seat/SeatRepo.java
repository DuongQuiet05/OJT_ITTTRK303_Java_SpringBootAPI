package com.ra.base_spring_boot.repository.seat;

import com.ra.base_spring_boot.model.entity.Seat;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SeatRepo extends JpaRepository<Seat,Integer> {
    boolean existsByBus_Id(Integer id);

    long countByBus_Id(Integer id);
}
