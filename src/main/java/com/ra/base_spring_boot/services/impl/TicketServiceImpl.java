package com.ra.base_spring_boot.services.impl;

import com.ra.base_spring_boot.dto.request.ticketCancellation.TicketCancellationRequest;
import com.ra.base_spring_boot.dto.response.ApiResponse;
import com.ra.base_spring_boot.dto.response.page.PaginationDTO;
import com.ra.base_spring_boot.dto.response.page.PaginationResponse;
import com.ra.base_spring_boot.exception.HttpBadRequest;
import com.ra.base_spring_boot.model.entity.TicketCancellation;
import com.ra.base_spring_boot.repository.ticketCancellation.TicketCancellationRepository;
import com.ra.base_spring_boot.services.TicketService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TicketServiceImpl implements TicketService {

    private final TicketCancellationRepository ticketCancellationRepository;

    @Override
    public ApiResponse<PaginationResponse<TicketCancellationRequest>> getAllTicketCancellations(
            int page, int size, String sort, String keyword
    ) {
        // Validate page
        if (page < 1 || size <= 0) {
            throw new HttpBadRequest("Page and size are invalid.");
        }

        // Validate sort
        String sortDir = (sort == null || sort.isBlank()) ? "desc" : sort.trim().toLowerCase();
        if (!sortDir.equals("asc") && !sortDir.equals("desc")) {
            throw new HttpBadRequest("Sort can only be 'asc' or 'desc'.");
        }

        Sort sortSpec = sortDir.equals("asc")
                ? Sort.by("canceledAt").ascending()
                : Sort.by("canceledAt").descending();

        Pageable pageable = PageRequest.of(page - 1, size, sortSpec);

        Page<TicketCancellation> cancellationPage;

        boolean hasKeyword = keyword != null && !keyword.isBlank();

        if (hasKeyword) {
            cancellationPage = ticketCancellationRepository.findByReasonContainingIgnoreCase(keyword.trim(), pageable);
        } else {
            cancellationPage = ticketCancellationRepository.findAll(pageable);
        }

        List<TicketCancellationRequest> items = cancellationPage.getContent()
                .stream()
                .map(this::toDto)
                .toList();

        PaginationDTO pagination = PaginationDTO.builder()
                .currentPage(page)
                .pageSize(size)
                .totalPages(cancellationPage.getTotalPages() == 0 ? 1 : cancellationPage.getTotalPages())
                .totalItems(cancellationPage.getTotalElements())
                .build();

        PaginationResponse<TicketCancellationRequest> result =
                PaginationResponse.<TicketCancellationRequest>builder()
                        .items(items)
                        .pagination(pagination)
                        .build();

        return ApiResponse.success(result, "Danh sách hủy vé");
    }

    private TicketCancellationRequest toDto(TicketCancellation cancellation) {
        return TicketCancellationRequest.builder()
                .ticketId(cancellation.getTicket().getId())
                .canceledById(cancellation.getCanceledBy().getId())
                .reason(cancellation.getReason())
                .refundAmount(cancellation.getRefundAmount())
                .canceledAt(cancellation.getCanceledAt())
                .build();
    }
}
