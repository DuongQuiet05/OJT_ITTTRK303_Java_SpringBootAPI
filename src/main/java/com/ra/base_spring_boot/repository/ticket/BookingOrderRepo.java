package com.ra.base_spring_boot.repository.ticket;

import com.ra.base_spring_boot.model.entity.BookingOrder;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface BookingOrderRepo extends JpaRepository<BookingOrder, Integer> {
    Optional<BookingOrder> findByOrderCode(String orderCode);
}