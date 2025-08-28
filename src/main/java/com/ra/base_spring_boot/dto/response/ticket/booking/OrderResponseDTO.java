package com.ra.base_spring_boot.dto.response.ticket.booking;

import com.ra.base_spring_boot.model.enums.OrderStatus;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@Builder
public class OrderResponseDTO {
    private Integer orderId;
    private String  orderCode;
    private OrderStatus status;         // PENDING
    private Double  totalAmount;
    private Integer totalTickets;
    private LocalDateTime createdAt;
}