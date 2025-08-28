package com.ra.base_spring_boot.repository.ticket;

import com.ra.base_spring_boot.model.entity.Ticket;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;

public interface TicketRepo extends JpaRepository<Ticket, Integer> {
    Ticket findTicketBySeat_Id(Integer seatId);
    @Query("select (count(t)>0) from Ticket t where t.schedule.id=:sid and t.seat.id=:seatId and t.status='PAID'")
    boolean existsPaid(@Param("sid") Integer scheduleId, @Param("seatId") Integer seatId);

    @Query("""
           select (count(t)>0) from Ticket t
           where t.schedule.id=:sid and t.seat.id=:seatId
             and t.status='PENDING' and (t.expiresAt is null or t.expiresAt > :now)
           """)
    boolean existsPendingAlive(@Param("sid") Integer scheduleId, @Param("seatId") Integer seatId, @Param("now") LocalDateTime now);
}
