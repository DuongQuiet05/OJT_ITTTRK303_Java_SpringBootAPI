package com.ra.base_spring_boot.services.impl;

import com.ra.base_spring_boot.dto.request.route.CreateRouteRequest;
import com.ra.base_spring_boot.dto.response.ApiResponse;
import com.ra.base_spring_boot.dto.response.page.PaginationDTO;
import com.ra.base_spring_boot.dto.response.page.PaginationResponse;
import com.ra.base_spring_boot.dto.response.route.RouteResponseDTO;
import com.ra.base_spring_boot.exception.HttpBadRequest;
import com.ra.base_spring_boot.model.entity.Route;
import com.ra.base_spring_boot.model.entity.Station;
import com.ra.base_spring_boot.model.enums.RouteStatus;
import com.ra.base_spring_boot.model.enums.StationStatus;
import com.ra.base_spring_boot.repository.route.RouteRepo;
import com.ra.base_spring_boot.repository.station.StationRepo;
import com.ra.base_spring_boot.services.RouteService;
import com.ra.base_spring_boot.validate.ValidDisplayList;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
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
public class RouteServiceImpl implements RouteService {

    private final RouteRepo routeRepo;
    private final ValidDisplayList validDisplayList;
    private final StationRepo stationRepo;

    @Override
    public ApiResponse<PaginationResponse<RouteResponseDTO>> listRoutes(
            int page, int size, String sort, String keyword, RouteStatus status
    ) {
        validDisplayList.validPage(page, size, (int) routeRepo.count());
        String sortDir = (sort == null || sort.isBlank()) ? "asc" : sort.trim().toLowerCase();
        validDisplayList.validSort(sortDir);

        Sort sortSpec = sortDir.equals("desc")
                ? Sort.by("createdAt").descending()
                : Sort.by("createdAt").ascending();

        Pageable pageable = PageRequest.of(page, size, sortSpec);

        // non-admin chỉ thấy ENABLED
        if (!isAdmin()) {
            status = RouteStatus.ENABLED;
        }

        Page<Route> routePage;
        boolean hasKeyword = keyword != null && !keyword.isBlank();
        String kw = hasKeyword ? keyword.trim() : null;

        if (hasKeyword && status != null) {
            routePage = routeRepo.searchByStationAndStatus(kw, status, pageable);
        } else if (hasKeyword) {
            routePage = routeRepo.searchByStation(kw, pageable);
        } else if (status != null) {
            routePage = routeRepo.findByStatus(status, pageable);
        } else {
            routePage = routeRepo.findAll(pageable);
        }

        List<RouteResponseDTO> items = routePage.getContent()
                .stream()
                .map(this::mapToResp)
                .toList();

        PaginationDTO pagination = PaginationDTO.builder()
                .currentPage(page)
                .pageSize(size)
                .totalPages(routePage.getTotalPages() == 0 ? 1 : routePage.getTotalPages())
                .totalItems(routePage.getTotalElements())
                .build();

        PaginationResponse<RouteResponseDTO> result = PaginationResponse.<RouteResponseDTO>builder()
                .items(items)
                .pagination(pagination)
                .build();

        return ApiResponse.success(result, "Route list");
    }

    @Override
    public ApiResponse<RouteResponseDTO> getRouteById(Integer id) {
        Route r = routeRepo.findByIdWithStations(id)
                .orElseThrow(() -> new NoSuchElementException("Route not found"));

        if (!isAdmin() && r.getStatus() != RouteStatus.ENABLED) {
            throw new NoSuchElementException("Route not found");
        }

        return ApiResponse.success(mapToResp(r), "Route detail");
    }


    @Transactional
    @Override
    public ApiResponse<RouteResponseDTO> createRoute(CreateRouteRequest req) {

        if (req.getDepartureStationId().equals(req.getArrivalStationId())) {
            throw new HttpBadRequest("Departure and arrival must be different stations");
        }

        Station dep = stationRepo.findById(req.getDepartureStationId())
                .orElseThrow(() -> new NoSuchElementException("Departure station not found"));
        Station arr = stationRepo.findById(req.getArrivalStationId())
                .orElseThrow(() -> new NoSuchElementException("Arrival station not found"));

         if (dep.getStatus() != StationStatus.ENABLED || arr.getStatus() != StationStatus.ENABLED) {
             throw new HttpBadRequest("Both stations must be ENABLED");
         }

        // không trùng tuyến cùng chiều (ngược chiều thì OK)
        if (routeRepo.existsByDepartureStationIdAndArrivalStationId(dep.getId(), arr.getId())) {
            throw new HttpBadRequest("Route already exists for this direction");
        }

        Route route = new Route();
        route.setDepartureStation(dep);
        route.setArrivalStation(arr);
        route.setPrice(req.getPrice());
        route.setDuration(req.getDuration());
        route.setDistance(req.getDistance());
        route.setStatus(RouteStatus.ENABLED);

        try {
            Route saved = routeRepo.save(route);
            return ApiResponse.success(mapToResp(saved), "Route created successfully");
        } catch (DataIntegrityViolationException e) {
            // phòng race: 2 request song song vượt qua check exists
            throw new HttpBadRequest("Route already exists for this direction");
        }
    }

    @Override
    public ApiResponse<Void> deleteRouteById(Integer id) {
        Route r = routeRepo.findByIdWithStations(id)
                .orElseThrow(() -> new NoSuchElementException("Route not found"));
        r.setStatus(RouteStatus.DISABLED);
        routeRepo.save(r);
        return ApiResponse.success(null, "Route deleted successfully");
    }


    //helper-----------------------------------------

    private RouteResponseDTO mapToResp(Route r) {
        return RouteResponseDTO.builder()
                .id(r.getId())
                .departureStationName(r.getDepartureStation().getName())
                .arrivalStationName(r.getArrivalStation().getName())
                .price(r.getPrice())
                .duration(r.getDuration())
                .distance(r.getDistance())
                .status(r.getStatus())
                .createdAt(r.getCreatedAt())
                .updatedAt(r.getUpdatedAt())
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
