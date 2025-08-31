package com.ra.base_spring_boot.services.impl;

import com.ra.base_spring_boot.dto.response.ApiResponse;
import com.ra.base_spring_boot.dto.response.ticketSnapshot.PopularRouteDTO;
import com.ra.base_spring_boot.dto.response.ticketSnapshot.PopularStationDTO;
import com.ra.base_spring_boot.dto.response.ticketSnapshot.TicketSearchDTO;
import com.ra.base_spring_boot.exception.HttpNotFound;
import com.ra.base_spring_boot.model.entity.TicketSnapshot;
import com.ra.base_spring_boot.repository.station.StationRepo;
import com.ra.base_spring_boot.repository.ticket.TicketSnapshotRepo;
import com.ra.base_spring_boot.services.TicketSnapshotService;
import lombok.RequiredArgsConstructor;
import org.apache.coyote.BadRequestException;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TicketSnapshotServiceImpl implements TicketSnapshotService {

    private final TicketSnapshotRepo ticketSnapshotRepo;
    private final StationRepo stationRepo;

    @Override
    public ApiResponse<List<PopularRouteDTO>> findTop5PopularRoutes() {
        List<Object[]> results = ticketSnapshotRepo.findTop5PopularRoutesRaw();

        if (results.isEmpty()) {
            throw new HttpNotFound("No popular route found.");
        }

        List<PopularRouteDTO> items = results.stream()
                .map(row -> PopularRouteDTO.builder()
                        .routeId(((Number) row[0]).longValue())
                        .ticketCount(((Number) row[1]).longValue())
                        .build())
                .collect(Collectors.toList());

        return ApiResponse.success(items, "The list of the most popular routes.");
    }

    @Override
    public ApiResponse<List<PopularStationDTO>> findTop5DepartureStations() {
        List<Object[]> results = ticketSnapshotRepo.findTop5DepartureStationsRaw();

        if (results == null || results.isEmpty()) {
            throw new HttpNotFound("No common departure bus station found.");
        }

        List<PopularStationDTO> items = results.stream()
                .map(row -> PopularStationDTO.builder()
                        .stationName((String) row[0])
                        .ticketCount(((Number) row[1]).longValue())
                        .build())
                .collect(Collectors.toList());

        return ApiResponse.success(items, "List of the 5 bus stations with the highest ticket sales.");
    }



    @Override
    public ApiResponse<List<PopularRouteDTO>> findTop5Companies() {
        List<Object[]> results = ticketSnapshotRepo.findTop5CompaniesRaw();

        if (results.isEmpty()) {
            throw new HttpNotFound("No popular bus stations found.");
        }

        List<PopularRouteDTO> items = results.stream()
                .map(row -> PopularRouteDTO.builder()
                        .routeId(((Number) row[0]).longValue())
                        .ticketCount(((Number) row[1]).longValue())
                        .build())
                .collect(Collectors.toList());

        return ApiResponse.success(items, "List of the 5 most popular bus companies.");
    }
    @Override
    public ApiResponse<List<TicketSearchDTO>> searchTickets(Integer departureId, Integer arrivalId, LocalDate departureDate) {
        // Validate tham số
//        if (departureId == null || arrivalId == null) {
//            throw new HttpNotFound("Ga đi và ga đến không được để trống");
//        }
//        if (departureId.equals(arrivalId)) {
//            throw new HttpNotFound("Ga đi và ga đến không được trùng nhau");
//        }
//        if (departureDate == null) {
//            throw new HttpNotFound("Ngày khởi hành không được để trống");
//        }
//        if (departureDate.isBefore(LocalDate.now())) {
//            throw new HttpNotFound("Ngày khởi hành không được nhỏ hơn ngày hiện tại");
//        }

        // Check ga có tồn tại không
        if (!stationRepo.existsById(departureId)) {
            throw new HttpNotFound("The station does not exist.");
        }
        if (!stationRepo.existsById(arrivalId)) {
            throw new HttpNotFound("The station does not exist");
        }

        // Query DB
        List<TicketSnapshot> tickets = ticketSnapshotRepo.searchTickets(departureId, arrivalId, departureDate);

        if (tickets.isEmpty()) {
            throw new HttpNotFound("No tickets matching the search criteria were found.");
        }

        // Map về DTO
        List<TicketSearchDTO> dtos = tickets.stream().map(ts -> TicketSearchDTO.builder()
                .ticketId(ts.getTicket().getId())
                .departureStation(ts.getTicket().getSchedule().getRoute().getDepartureStation().getName())
                .arrivalStation(ts.getTicket().getSchedule().getRoute().getArrivalStation().getName())
                .departureTime(ts.getTicket().getDepartureTime())
                .arrivalTime(ts.getTicket().getArrivalTime())
                .price(ts.getTicket().getPrice())
                .build()
        ).toList();

        return ApiResponse.success(dtos, "Ticket list based on the search.");
    }


}

