package com.ra.base_spring_boot.controller.bus;

import com.ra.base_spring_boot.dto.response.ApiResponse;
import com.ra.base_spring_boot.dto.response.page.PaginationResponse;
import com.ra.base_spring_boot.dto.response.reviewResponse.ReviewResponse;
import com.ra.base_spring_boot.model.enums.BusReviewStatus;
import com.ra.base_spring_boot.services.BusReviewService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/bus-reviews")
@RequiredArgsConstructor
@Tag(name = "Bus Reviews")
public class BusReviewController {

    private final BusReviewService busReviewService;

    @Operation(summary = "Hiển thị đánh giá theo xe (public). Admin/Staff có thể lọc theo status")
    @GetMapping("/list/{busId}")
    public ApiResponse<PaginationResponse<ReviewResponse>> getReviewsByBus(
            @PathVariable Integer busId,
            @RequestParam(defaultValue = "1")int page,
            @RequestParam(defaultValue = "10")int size,
            @RequestParam(required = false) Integer companyId,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "rating") String sortBy,
            @RequestParam(defaultValue = "DESC") String direction,
            @RequestParam(required = false) BusReviewStatus status
    ) {
        return busReviewService.getReviewsByBus(
                busId, page, size, companyId, keyword, sortBy, direction, status
        );
    }
}