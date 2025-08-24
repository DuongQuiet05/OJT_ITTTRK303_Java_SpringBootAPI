package com.ra.base_spring_boot.repository.seat;

import com.ra.base_spring_boot.model.entity.Seat;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface SeatRepo extends JpaRepository<Seat,Integer> {
    boolean existsByBus_Id(Integer id);

    long countByBus_Id(Integer id);

    @Query(value = """
        SELECT MAX(CAST(SUBSTRING(s.seat_number_name, 2) AS UNSIGNED))
        FROM seat s
        WHERE s.bus_id = :busId AND s.seat_number_name REGEXP '^S[0-9]+'
        """, nativeQuery = true)
    Integer findMaxSNumber(@Param("busId") Integer busId);

    List<Seat> findByBus_Id(Integer busId);
}
