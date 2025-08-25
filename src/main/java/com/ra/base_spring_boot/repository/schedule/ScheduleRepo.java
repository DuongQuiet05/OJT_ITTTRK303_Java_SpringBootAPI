package com.ra.base_spring_boot.repository.schedule;

import com.ra.base_spring_boot.model.entity.Schedule;
import com.ra.base_spring_boot.model.enums.ScheduleStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDateTime;
import java.util.Collection;

public interface ScheduleRepo extends JpaRepository<Schedule,Integer> {
    @Query("""
      select (count(s) > 0) from Schedule s
      where s.bus.id = :busId
        and s.status in :activeStatuses
        and (:departure < s.arrivalTime and :arrival > s.departureTime)
    """)
    boolean existsOverlap(Integer busId,
                          LocalDateTime departure,
                          LocalDateTime arrival,
                          Collection<ScheduleStatus> activeStatuses); // kiểm tra trùng lịch
}
