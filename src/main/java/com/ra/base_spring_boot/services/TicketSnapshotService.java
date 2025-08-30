package com.ra.base_spring_boot.services;

import com.ra.base_spring_boot.dto.response.ApiResponse;
import com.ra.base_spring_boot.dto.response.ticketSnapshot.PopularRouteDTO;

import java.util.List;

public interface TicketSnapshotService {
    ApiResponse<List<PopularRouteDTO>> findTop5PopularRoutes();
}
