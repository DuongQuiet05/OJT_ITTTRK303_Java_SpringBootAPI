package com.ra.base_spring_boot.dto.response.ticket.booking;

import com.ra.base_spring_boot.model.enums.TicketStatus;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@Builder
public class TicketResponseDTO {
    private Integer ticketId;
    private Integer scheduleId;
    private Integer seatId;
    private String  seatNumber;
    private Double  price;
    private TicketStatus status;        // PENDING sau khi tạo
    private LocalDateTime expiresAt;    // TTL thanh toán
}
