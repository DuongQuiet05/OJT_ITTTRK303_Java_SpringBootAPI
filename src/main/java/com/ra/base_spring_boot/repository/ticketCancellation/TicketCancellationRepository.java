package com.ra.base_spring_boot.repository.ticketCancellation;

import com.ra.base_spring_boot.model.entity.TicketCancellation;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.Optional;

public interface TicketCancellationRepository extends JpaRepository<TicketCancellation, Integer> {
    Page<TicketCancellation> findByReasonContainingIgnoreCase(String keyword, Pageable pageable);
    Optional<TicketCancellation> findByTicket_Id(Integer ticketId);
}
