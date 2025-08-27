package com.ra.base_spring_boot.services.impl;

import com.ra.base_spring_boot.dto.request.schedule.CreateScheduleRequest;
import com.ra.base_spring_boot.dto.response.ApiResponse;
import com.ra.base_spring_boot.dto.response.schedule.ScheduleResponseDTO;
import com.ra.base_spring_boot.exception.HttpBadRequest;
import com.ra.base_spring_boot.model.entity.*;
import com.ra.base_spring_boot.model.enums.*;
import com.ra.base_spring_boot.repository.bus.BusCompanyStationRepo;
import com.ra.base_spring_boot.repository.bus.BusRepo;
import com.ra.base_spring_boot.repository.route.RouteRepo;
import com.ra.base_spring_boot.repository.schedule.ScheduleRepo;
import com.ra.base_spring_boot.repository.seat.SeatRepo;
import com.ra.base_spring_boot.services.ScheduleService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;


@Service
@RequiredArgsConstructor
public class ScheduleServiceImpl implements ScheduleService {

    private static final long LEAD_MINUTES = 30;
    private final RouteRepo routeRepo;
    private final BusRepo busRepo;
    private final ScheduleRepo scheduleRepo;
    private final SeatRepo seatRepo;
    private final BusCompanyStationRepo companyStationRepo;

    @Override
    @Transactional
    public ApiResponse<ScheduleResponseDTO> create(CreateScheduleRequest req) {
        Route route = routeRepo.findById(req.getRouteId())
                .orElseThrow(() -> new HttpBadRequest("Route not found"));
        Bus bus = busRepo.findById(req.getBusId())
                .orElseThrow(() -> new HttpBadRequest("Bus not found"));

        validArgs(route, bus);

        // Time rules
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime departure = req.getDepartureTime();
        if (departure.isBefore(now.plusMinutes(LEAD_MINUTES))) {
            throw new HttpBadRequest("Departure time must be at least " + LEAD_MINUTES + " minutes from now");
        }
        Integer duration = route.getDuration();
        if (duration == null || duration <= 0) {
            throw new HttpBadRequest("Route duration must be positive");
        }
        LocalDateTime arrival = departure.plusMinutes(duration);
        if (!arrival.isAfter(departure)) {
            throw new HttpBadRequest("Arrival time must be after departure time");
        }

        //  Chống chồng chéo lịch cho cùng bus
        boolean overlap = scheduleRepo.existsOverlap(
                bus.getId(), departure, arrival, List.of(ScheduleStatus.AVAILABLE)
        );
        if (overlap) {
            throw new HttpBadRequest("The bus has another schedule overlapping this time window");
        }

        //  Ghế
        long activeSeats = seatRepo.countByBus_IdAndStatusNot(bus.getId(), SeatStatus.DISABLED);
        int totalSeats = Math.toIntExact(activeSeats);
        int availableSeat = totalSeats;

        Schedule s = new Schedule();
        s.setRoute(route);
        s.setBus(bus);
        s.setDepartureTime(departure);
        s.setArrivalTime(arrival);
        s.setStatus(ScheduleStatus.AVAILABLE);
        s.setTotalSeats(totalSeats);
        s.setAvailableSeat(availableSeat);

        try {
            Schedule saved = scheduleRepo.save(s);
            return ApiResponse.success(mapToResp(saved), "Create schedule successfully");
        } catch (DataIntegrityViolationException e) {

            throw new HttpBadRequest("This bus already has a schedule at the same departure time");
        }
    }

    // helpers -----------------

    private void validArgs(Route route, Bus bus) {
        // trạng thái
        if (route.getStatus() != RouteStatus.ENABLED) {
            throw new HttpBadRequest("Route is not active");
        }
        if (bus.getStatus() != BusStatus.ENABLED) {
            throw new HttpBadRequest("Bus is not active");
        }
        BusCompany company = bus.getCompany();
        if (company == null || company.getStatus() != BusCompanyStatus.ENABLED) {
            throw new HttpBadRequest("Bus company is not active");
        }
        Station dep = route.getDepartureStation();
        Station arr = route.getArrivalStation();
        if (dep.getStatus() != StationStatus.ENABLED || arr.getStatus() != StationStatus.ENABLED) {
            throw new HttpBadRequest("Station is not active");
        }

        // company phải phục vụ cả 2 bến của route
        Integer cid = company.getId();
        boolean serveDep = companyStationRepo.existsByCompany_IdAndStation_Id(cid, dep.getId());
        boolean serveArr = companyStationRepo.existsByCompany_IdAndStation_Id(cid, arr.getId());
        if (!serveDep || !serveArr) {
            throw new HttpBadRequest("Company does not serve one of the route's stations");
        }
    }

    private ScheduleResponseDTO mapToResp(Schedule s) {
        ScheduleResponseDTO dto = new ScheduleResponseDTO();
        dto.setId(s.getId());
        dto.setRouteId(s.getRoute().getId());
        dto.setDepartureStationId(s.getRoute().getDepartureStation().getId());
        dto.setDepartureStationName(s.getRoute().getDepartureStation().getName());
        dto.setArrivalStationId(s.getRoute().getArrivalStation().getId());
        dto.setArrivalStationName(s.getRoute().getArrivalStation().getName());

        dto.setBusId(s.getBus().getId());
        dto.setBusName(s.getBus().getName());
        dto.setLicensePlate(s.getBus().getLicensePlate());
        dto.setCompanyId(s.getBus().getCompany().getId());
        dto.setCompanyName(s.getBus().getCompany().getCompanyName());

        dto.setDepartureTime(s.getDepartureTime());
        dto.setArrivalTime(s.getArrivalTime());
        dto.setDuration(s.getRoute().getDuration());
        dto.setDistance(s.getRoute().getDistance());
        dto.setRoutePrice(s.getRoute().getPrice());

        dto.setTotalSeats(s.getTotalSeats());
        dto.setAvailableSeat(s.getAvailableSeat());
        dto.setStatus(s.getStatus());
        return dto;
    }
}
