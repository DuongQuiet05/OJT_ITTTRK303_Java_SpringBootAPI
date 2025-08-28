package com.ra.base_spring_boot.dto.response.ticket.booking;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@Builder
public class BookingTicketResponseDTO {
    private List<TicketResponseDTO> tickets;     // >= 1
    private OrderResponseDTO order;              // null nếu chỉ 1 vé
    private PaymentResponseDTO payment;          // null nếu CASH
}
