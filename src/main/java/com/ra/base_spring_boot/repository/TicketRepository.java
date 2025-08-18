package com.ra.base_spring_boot.repository;

import com.ra.base_spring_boot.dto.resp.PopularRouteResponseDTO;
import com.ra.base_spring_boot.model.entity.Ticket;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

public interface TicketRepository extends JpaRepository<Ticket, Integer> {

    @Query("SELECT COUNT(t) > 0 FROM Ticket t " +
            "WHERE t.schedule.id = :scheduleId " +
            "AND t.seat.id = :seatId " +
            "AND t.status = 'BOOKED'")
    boolean existsBookedByScheduleAndSeat(@Param("scheduleId") Integer scheduleId,
                                          @Param("seatId") Integer seatId);
    @Query("SELECT new com.ra.base_spring_boot.dto.resp.PopularRouteResponseDTO(" +
            "r.id, " +
            "r.departureStation.name, " +
            "r.departureStation.location, " +
            "r.arrivalStation.name, " +
            "r.arrivalStation.location, " +
            "COUNT(t.id)) " +
            "FROM Ticket t " +
            "JOIN t.schedule s " +
            "JOIN s.route r " +
            "GROUP BY r.id, r.departureStation.name, r.departureStation.location, r.arrivalStation.name, r.arrivalStation.location " +
            "ORDER BY COUNT(t.id) DESC")
    List<PopularRouteResponseDTO> findPopularRoutes();
}
