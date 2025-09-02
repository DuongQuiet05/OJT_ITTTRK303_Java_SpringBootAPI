package com.ra.base_spring_boot.controller.homeController;

import com.ra.base_spring_boot.dto.response.ApiResponse;
import com.ra.base_spring_boot.dto.response.ticketSnapshot.PopularRouteDTO;
import com.ra.base_spring_boot.services.TicketSnapshotService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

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
}
