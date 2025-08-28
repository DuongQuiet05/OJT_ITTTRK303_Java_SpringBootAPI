package com.ra.base_spring_boot.repository.ticket;

import com.ra.base_spring_boot.model.entity.Ticket;
import org.springframework.data.jpa.repository.JpaRepository;


public interface TicketRepo extends JpaRepository<Ticket, Integer> {
    Ticket findTicketBySeat_Id(Integer seatId);
}
