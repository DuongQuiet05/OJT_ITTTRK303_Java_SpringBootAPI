package com.ra.base_spring_boot.services.impl;

import com.ra.base_spring_boot.dto.response.ApiResponse;
import com.ra.base_spring_boot.dto.response.ticketSnapshot.PopularRouteDTO;
import com.ra.base_spring_boot.exception.HttpNotFound; // <-- custom exception
import com.ra.base_spring_boot.model.entity.TicketSnapshot;
import com.ra.base_spring_boot.repository.ticket.TicketSnapshotRepo;
import com.ra.base_spring_boot.services.TicketSnapshotService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TicketSnapshotServiceImpl implements TicketSnapshotService {

    private final TicketSnapshotRepo ticketSnapshotRepo;

    @Override
    public ApiResponse<List<PopularRouteDTO>> findTop5PopularRoutes() {
        List<Object[]> results = ticketSnapshotRepo.findTop5PopularRoutesRaw();

        if (results.isEmpty()) {
            throw new HttpNotFound("Không tìm thấy tuyến đường phổ biến nào.");
        }

        List<PopularRouteDTO> items = results.stream()
                .map(row -> PopularRouteDTO.builder()
                        .routeId(((Number) row[0]).longValue())
                        .ticketCount(((Number) row[1]).longValue())
                        .build())
                .collect(Collectors.toList());

        return ApiResponse.success(items, "Danh sách tuyến đường phổ biến nhất");
    }


}
