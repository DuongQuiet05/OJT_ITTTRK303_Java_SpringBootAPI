package com.ra.base_spring_boot.services;

import com.ra.base_spring_boot.dto.request.ticket.booking.BookingTicketRequest;
import com.ra.base_spring_boot.dto.request.ticketCancellation.TicketCancellationRequest;
import com.ra.base_spring_boot.dto.response.ApiResponse;
import com.ra.base_spring_boot.dto.response.page.PaginationResponse;
import com.ra.base_spring_boot.dto.response.ticket.booking.BookingTicketResponseDTO;
import com.ra.base_spring_boot.security.principle.AccountPrincipal;

public interface TicketService {
    ApiResponse<BookingTicketResponseDTO> book(BookingTicketRequest req, AccountPrincipal principal);
}
