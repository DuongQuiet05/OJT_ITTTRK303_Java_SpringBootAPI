package com.ra.base_spring_boot.dto.request.ticket.cancel;

import lombok.*;

import java.util.List;

@NoArgsConstructor
@AllArgsConstructor
@Builder
@Getter
@Setter
public class CancelByScheduleResponse {
    private Integer scheduleId;
    private Integer accountId;
    private List<Integer> releasedHoldIds;
    private List<CancelledTicketDTO> cancelledTickets;
}