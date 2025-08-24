package com.ra.base_spring_boot.controller.route;

import com.ra.base_spring_boot.dto.response.ApiResponse;
import com.ra.base_spring_boot.dto.response.page.PaginationResponse;
import com.ra.base_spring_boot.dto.response.route.RouteResponseDTO;
import com.ra.base_spring_boot.model.enums.RouteStatus;
import com.ra.base_spring_boot.services.RouteService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/routes")
@RequiredArgsConstructor
@Tag(name = "Route")
public class RouteController {

    private final RouteService routeService;

    @Operation(summary = "List routes")
    @GetMapping
    public ApiResponse<PaginationResponse<RouteResponseDTO>> listRoutes(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "asc") String sort,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false, defaultValue = "ENABLED") RouteStatus status
    ) {
        return routeService.listRoutes(page, size, sort, keyword, status);
    }


    @Operation(summary = "Get route detail")
    @GetMapping("/detail/{id}")
    public ApiResponse<RouteResponseDTO> getRouteById(@PathVariable Integer id) {
        return routeService.getRouteById(id);
    }
}
