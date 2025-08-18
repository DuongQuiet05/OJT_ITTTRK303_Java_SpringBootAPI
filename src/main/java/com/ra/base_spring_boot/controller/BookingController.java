package com.ra.base_spring_boot.controller;

import com.ra.base_spring_boot.dto.req.BookTicketRequest;
import com.ra.base_spring_boot.dto.req.CancelTicketRequest;
import com.ra.base_spring_boot.dto.resp.ApiResponse;
import com.ra.base_spring_boot.dto.resp.TicketResponseDTO;
import com.ra.base_spring_boot.model.entity.Account;
import com.ra.base_spring_boot.service.BookingService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/booking")
@RequiredArgsConstructor
public class BookingController {

    private final BookingService bookingService;

    @PostMapping
    public ApiResponse<TicketResponseDTO> bookTicket(@RequestBody BookTicketRequest request,
                                                     @AuthenticationPrincipal Account currentUser) {
        TicketResponseDTO dto = bookingService.bookTicket(request, currentUser);
        return ApiResponse.success(dto, "Đặt vé thành công");
    }

    @PostMapping("/{ticketId}/cancel")
    public ApiResponse<TicketResponseDTO> cancelTicket(@PathVariable Integer ticketId,
                                                       @RequestBody CancelTicketRequest request,
                                                       @AuthenticationPrincipal Account currentUser) {
        TicketResponseDTO dto = bookingService.cancelTicket(ticketId, request, currentUser);
        return ApiResponse.success(dto, "Hủy vé thành công");
    }
}
