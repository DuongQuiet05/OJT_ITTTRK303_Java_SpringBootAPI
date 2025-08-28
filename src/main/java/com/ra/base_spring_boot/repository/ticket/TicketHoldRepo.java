package com.ra.base_spring_boot.repository.ticket;


import com.ra.base_spring_boot.model.entity.TicketHold;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface TicketHoldRepo extends JpaRepository<TicketHold, Integer> {
    @Query("""
           select th from TicketHold th
           where th.schedule.id=:scheduleId and th.seat.id=:seatId and th.expiresAt > :now
           """)
    List<TicketHold> findActive(@Param("scheduleId") Integer scheduleId,
                                @Param("seatId") Integer seatId,
                                @Param("now") LocalDateTime now);

    @Modifying
    @Query("delete from TicketHold th where th.expiresAt <= :now")
    int deleteExpired(@Param("now") LocalDateTime now);

    @Modifying
    @Query("delete from TicketHold th where th.schedule.id=:scheduleId and th.seat.id=:seatId")
    void deleteByScheduleAndSeat(@Param("scheduleId") Integer scheduleId, @Param("seatId") Integer seatId);

    boolean existsBySchedule_IdAndSeat_IdAndExpiresAtAfter(Integer scheduleId,
                                                           Integer seatId,
                                                           LocalDateTime now);
}