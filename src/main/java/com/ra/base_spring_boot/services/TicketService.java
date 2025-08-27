package com.ra.base_spring_boot.services;

import com.ra.base_spring_boot.dto.request.ticketCancellation.TicketCancellationRequest;
import com.ra.base_spring_boot.dto.response.ApiResponse;
import com.ra.base_spring_boot.dto.response.page.PaginationResponse;

public interface TicketService {
    ApiResponse<PaginationResponse<TicketCancellationRequest>> getAllTicketCancellations(int page, int size, String sort, String keyword);
}
