package com.ra.base_spring_boot.dto.response.ticket.cancel;

import com.ra.base_spring_boot.model.enums.TicketStatus;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@Builder
public class CancelTicketResponse {
    private Integer ticketId;
    private TicketStatus oldStatus;
    private TicketStatus newStatus;          // CANCELLED hoặc REFUNDED (nếu refund ngay)
    private Double refundAmount;             // 0 nếu không đủ điều kiện
    private LocalDateTime canceledAt;
    private String policyApplied;            // tên policy / scope
}
