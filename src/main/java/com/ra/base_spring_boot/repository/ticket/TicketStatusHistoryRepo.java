package com.ra.base_spring_boot.repository.ticket;

import com.ra.base_spring_boot.model.entity.TicketStatusHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface TicketStatusHistoryRepo extends JpaRepository<TicketStatusHistory,Integer> {
}
