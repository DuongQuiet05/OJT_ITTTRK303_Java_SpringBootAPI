package com.ra.base_spring_boot.services.impl;

import com.ra.base_spring_boot.dto.response.ApiResponse;
import com.ra.base_spring_boot.dto.response.page.PaginationDTO;
import com.ra.base_spring_boot.dto.response.page.PaginationResponse;
import com.ra.base_spring_boot.dto.response.reviewResponse.ReviewResponse;
import com.ra.base_spring_boot.exception.HttpBadRequest;
import com.ra.base_spring_boot.model.entity.BusReview;
import com.ra.base_spring_boot.model.enums.BusReviewStatus;
import com.ra.base_spring_boot.repository.busReviewRepo.BusReviewRepo;
import com.ra.base_spring_boot.services.BusReviewService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class BusReviewServiceImpl implements BusReviewService {
    private final BusReviewRepo reviewRepo;

    @Override
    public ApiResponse<PaginationResponse<ReviewResponse>> getReviewsByBus(
            Integer busId, int page, int size, Integer companyId,
            String keyword, String sortBy, String direction, BusReviewStatus status
    ) {
        if (sortBy == null || sortBy.isBlank() || !sortBy.equalsIgnoreCase("rating")) {
            throw new HttpBadRequest("sortBy can only be 'rating'.");
        }

        if (direction == null || direction.isBlank()
                || !(direction.equalsIgnoreCase("ASC") || direction.equalsIgnoreCase("DESC"))) {
            throw new HttpBadRequest("direction chỉ được phép là 'ASC' hoặc 'DESC'");
        }

        Sort sortSpec = direction.equalsIgnoreCase("ASC")
                ? Sort.by(sortBy).ascending()
                : Sort.by(sortBy).descending();

        Pageable pageable = PageRequest.of(page - 1, size, sortSpec);

        if (!isAdmin()) {
            status = BusReviewStatus.ENABLED;
        }

        Page<BusReview> reviewPage;

        boolean hasKeyword = keyword != null && !keyword.isBlank();

        if (hasKeyword && status != null) {
            reviewPage = reviewRepo.findByBus_IdAndStatusAndReviewContainingIgnoreCase(busId, status, keyword.trim(), pageable);
        } else if (hasKeyword) {
            reviewPage = reviewRepo.findByBusIdAndReviewContainingIgnoreCase(busId, keyword.trim(), pageable);
        } else if (status != null) {
            reviewPage = reviewRepo.findByBus_IdAndStatus(busId, status, pageable);
        } else {
            reviewPage = reviewRepo.findByBus_Id(busId, pageable);
        }

        List<ReviewResponse> items = reviewPage.getContent()
                .stream()
                .map(this::toDto)
                .toList();

        PaginationDTO pagination = PaginationDTO.builder()
                .currentPage(page)
                .pageSize(size)
                .totalPages(reviewPage.getTotalPages() == 0 ? 1 : reviewPage.getTotalPages())
                .totalItems(reviewPage.getTotalElements())
                .build();

        PaginationResponse<ReviewResponse> result =
                PaginationResponse.<ReviewResponse>builder()
                        .items(items)
                        .pagination(pagination)
                        .build();

        return ApiResponse.success(result, "Successfully retrieved reviews");
    }

    private ReviewResponse toDto(BusReview review) {
        return ReviewResponse.builder()
                .id(review.getId())
                .rating(review.getRating())
                .review(review.getReview())
                .reviewerName(review.getAccount().getFirstName() + " " + review.getAccount().getLastName())
                .createdAt(review.getCreatedAt())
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
