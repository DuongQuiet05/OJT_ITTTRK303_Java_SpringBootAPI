package com.ra.base_spring_boot.repository;

import com.ra.base_spring_boot.model.entity.Ticket;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface TicketRepository extends JpaRepository<Ticket, Integer> {

    @Query("SELECT COUNT(t) > 0 FROM Ticket t " +
            "WHERE t.schedule.id = :scheduleId " +
            "AND t.seat.id = :seatId " +
            "AND t.status = 'BOOKED'")
    boolean existsBookedByScheduleAndSeat(@Param("scheduleId") Integer scheduleId,
                                          @Param("seatId") Integer seatId);
}
