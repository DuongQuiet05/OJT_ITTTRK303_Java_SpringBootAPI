package com.ra.base_spring_boot.services.impl;

import com.ra.base_spring_boot.dto.response.ApiResponse;
import com.ra.base_spring_boot.dto.response.page.PaginationDTO;
import com.ra.base_spring_boot.dto.response.page.PaginationResponse;
import com.ra.base_spring_boot.dto.response.seat.SeatResponseDTO;
import com.ra.base_spring_boot.exception.HttpForbiden;
import com.ra.base_spring_boot.model.entity.Bus;
import com.ra.base_spring_boot.model.entity.Seat;
import com.ra.base_spring_boot.model.enums.SeatStatus;
import com.ra.base_spring_boot.repository.bus.BusRepo;
import com.ra.base_spring_boot.repository.seat.SeatRepo;
import com.ra.base_spring_boot.services.SeatService;
import com.ra.base_spring_boot.validate.ValidDisplayList;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.NoSuchElementException;

@Service
@RequiredArgsConstructor
public class SeatServiceImpl implements SeatService {

    private final SeatRepo seatRepo;
    private final BusRepo busRepo;
    private final ValidDisplayList validDisplayList;

    @Override
    public ApiResponse<PaginationResponse<SeatResponseDTO>> listSeatsByBus(
            Integer busId, int page, int size, String sort, String keyword, SeatStatus status
    ) {
        Bus bus = busRepo.findById(busId)
                .orElseThrow(() -> new NoSuchElementException("Bus not found"));

        validDisplayList.validPage(page, size, (int) seatRepo.countByBusId(busId));

        String sortDir = (sort == null || sort.isBlank()) ? "asc" : sort.trim().toLowerCase();
        validDisplayList.validSort(sortDir);

        Sort sortSpec = sortDir.equals("desc")
                ? Sort.by("createdAt").descending()
                : Sort.by("createdAt").ascending();

        Pageable pageable = PageRequest.of(page, size, sortSpec);

        boolean isAdmin = isAdmin();
        boolean hasKeyword = keyword != null && !keyword.isBlank();
        String kw = hasKeyword ? keyword.trim() : null;

        // Rule: non-admin không được xem DISABLED
        if (!isAdmin && status == SeatStatus.DISABLED) {
            throw new HttpForbiden("You are not allowed to view disabled seats");
        }

        Page<Seat> seatPage = querySeats(busId, kw, status, isAdmin(), pageable);

        List<SeatResponseDTO> items = seatPage.getContent()
                .stream()
                .map(this::mapToResp)
                .toList();

        PaginationDTO pagination = PaginationDTO.builder()
                .currentPage(page)
                .pageSize(size)
                .totalPages(seatPage.getTotalPages() == 0 ? 1 : seatPage.getTotalPages())
                .totalItems(seatPage.getTotalElements())
                .build();

        PaginationResponse<SeatResponseDTO> result = PaginationResponse.<SeatResponseDTO>builder()
                .items(items)
                .pagination(pagination)
                .build();

        return ApiResponse.success(result, "Seat list for bus " + bus.getName());
    }

    // helper --------------------------------------

    private Page<Seat> querySeats(Integer busId,
                                  String kw,
                                  SeatStatus status,
                                  boolean isAdmin,
                                  Pageable pageable) {
        boolean hasKeyword = kw != null && !kw.isBlank();

        if (!isAdmin) {
            // Non-admin
            if (status == SeatStatus.DISABLED) {
                throw new HttpForbiden("You are not allowed to view disabled seats");
            }

            if (hasKeyword) {
                // keyword + exclude DISABLED
                if (status == null) {
                    return seatRepo.searchByBusAndKeywordAndStatusNot(busId, kw, SeatStatus.DISABLED, pageable);
                } else {
                    // keyword + filter theo status (AVAILABLE/BOOKED)
                    return seatRepo.searchByBusAndKeywordAndStatus(busId, kw, status, pageable);
                }
            } else {

                if (status == null) {
                    // không keyword + exclude DISABLED
                    return seatRepo.findByBusIdAndStatusNot(busId, SeatStatus.DISABLED, pageable);
                } else {
                    // không keyword + filter status (AVAILABLE/BOOKED)
                    return seatRepo.findByBusIdAndStatus(busId, status, pageable);
                }
            }
        } else {
            // Admin: full quyền
            if (hasKeyword) {
                return (status == null)
                        ? seatRepo.searchByBusAndKeyword(busId, kw, pageable)
                        : seatRepo.searchByBusAndKeywordAndStatus(busId, kw, status, pageable);
            } else {
                return (status == null)
                        ? seatRepo.findByBusId(busId, pageable)
                        : seatRepo.findByBusIdAndStatus(busId, status, pageable);
            }
        }
    }


    private SeatResponseDTO mapToResp(Seat s) {
        return SeatResponseDTO.builder()
                .id(s.getId())
                .seatNumberName(s.getSeatNumberName())
                .seatType(s.getSeatType())
                .status(s.getStatus())
                .priceForSeatType(s.getPriceForSeatType())
                .createdAt(s.getCreatedAt())
                .updatedAt(s.getUpdatedAt())
                .busId(s.getBus().getId())
                .busName(s.getBus().getName())
                .build();
    }

    private boolean isAdmin() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null) return false;
        for (GrantedAuthority a : auth.getAuthorities()) {
            String r = a.getAuthority();
            if ("ROLE_ADMIN".equals(r) || "ADMIN".equals(r)) return true;
        }
        return false;
    }
}
