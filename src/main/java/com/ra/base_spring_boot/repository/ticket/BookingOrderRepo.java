package com.ra.base_spring_boot.repository.ticket;

import com.ra.base_spring_boot.model.entity.BookingOrder;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;
import java.util.Set;

public interface BookingOrderRepo extends JpaRepository<BookingOrder, Integer> {
    Optional<BookingOrder> findByOrderCode(String orderCode);

    @Query("""
 select distinct oi.order from BookingOrderItem oi
  where oi.ticket.id in :ticketIds
""")
    List<BookingOrder> findOrdersByAnyTicketIds(Set<Integer> ticketIds);

}