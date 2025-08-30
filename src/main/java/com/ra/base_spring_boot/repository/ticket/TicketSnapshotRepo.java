package com.ra.base_spring_boot.repository.ticket;

import com.ra.base_spring_boot.dto.response.ticketSnapshot.PopularRouteDTO;
import com.ra.base_spring_boot.model.entity.TicketSnapshot;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface TicketSnapshotRepo extends JpaRepository<TicketSnapshot, Integer> {
    @Query(value = """
    SELECT 
        ts.route_id_snapshot,
        COUNT(ts.id) AS total_tickets
    FROM ticket_snapshot ts
    GROUP BY ts.route_id_snapshot
    ORDER BY total_tickets DESC, ts.route_id_snapshot ASC
    LIMIT 5
    """, nativeQuery = true)
    List<Object[]> findTop5PopularRoutesRaw();


}
