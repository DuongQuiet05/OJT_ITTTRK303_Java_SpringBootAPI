package com.ra.base_spring_boot.repository.ticket;

import com.ra.base_spring_boot.model.entity.TicketSnapshot;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface TicketSnapshotRepo extends JpaRepository<TicketSnapshot, Integer> {
}
