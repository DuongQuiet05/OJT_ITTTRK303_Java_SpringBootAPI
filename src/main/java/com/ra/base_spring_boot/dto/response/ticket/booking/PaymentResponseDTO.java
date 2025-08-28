package com.ra.base_spring_boot.dto.response.ticket.booking;

import com.ra.base_spring_boot.model.enums.PaymentMethod;
import com.ra.base_spring_boot.model.enums.PaymentStatus;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Builder
public class PaymentResponseDTO {
    private Integer paymentId;
    private PaymentStatus status;       // PENDING
    private PaymentMethod method;       // CASH/ONLINE
    private Integer paymentProviderId;  // null nếu CASH
    private String orderCode;           // ONLINE multi-seat
}
