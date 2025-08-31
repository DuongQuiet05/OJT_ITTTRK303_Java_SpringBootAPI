package com.ra.base_spring_boot.controller.homeController;

import com.ra.base_spring_boot.dto.response.ApiResponse;
import com.ra.base_spring_boot.dto.response.ticketSnapshot.PopularRouteDTO;
import com.ra.base_spring_boot.dto.response.ticketSnapshot.PopularStationDTO;
import com.ra.base_spring_boot.dto.response.ticketSnapshot.TicketSearchDTO;
import com.ra.base_spring_boot.model.entity.TicketSnapshot;
import com.ra.base_spring_boot.services.TicketSnapshotService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/home")
@RequiredArgsConstructor
public class HomeController {

    private final TicketSnapshotService ticketSnapshotService;

    @GetMapping("/popular-routes")
    public ApiResponse<List<PopularRouteDTO>> getTop5PopularRoutes() {
        return ticketSnapshotService.findTop5PopularRoutes();
    }

    @GetMapping("/popular-stations")
    public ApiResponse<List<PopularStationDTO>> getTop5PopularStations() {
        return ticketSnapshotService.findTop5DepartureStations();
    }

    @GetMapping("/popular-companies")
    public ApiResponse<List<PopularRouteDTO>> getTop5PopularCompanies() {
        return ticketSnapshotService.findTop5Companies();
    }

    @GetMapping("/tickets/search")
    public ApiResponse<List<TicketSearchDTO>> searchTickets(
            @RequestParam(required = false) Integer departureId,
            @RequestParam(required = false) Integer arrivalId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate departureDate
    ) {
        return ticketSnapshotService.searchTickets(departureId, arrivalId, departureDate);
    }

}
