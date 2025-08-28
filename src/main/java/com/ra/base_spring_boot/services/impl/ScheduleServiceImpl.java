package com.ra.base_spring_boot.services.impl;

import com.ra.base_spring_boot.dto.request.schedule.CreateScheduleRequest;
import com.ra.base_spring_boot.dto.response.ApiResponse;
import com.ra.base_spring_boot.dto.response.page.PaginationDTO;
import com.ra.base_spring_boot.dto.response.page.PaginationResponse;
import com.ra.base_spring_boot.dto.response.route.RouteResponseDTO;
import com.ra.base_spring_boot.dto.response.schedule.ExportScheduleRow;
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
import com.ra.base_spring_boot.validate.ValidDisplayList;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.util.Assert;

import java.io.ByteArrayOutputStream;
import java.time.*;
import java.util.List;
import java.util.NoSuchElementException;


@Service
@RequiredArgsConstructor
public class ScheduleServiceImpl implements ScheduleService {

    private static final long LEAD_MINUTES = 30;
    private final RouteRepo routeRepo;
    private final BusRepo busRepo;
    private final ScheduleRepo scheduleRepo;
    private final SeatRepo seatRepo;
    private final BusCompanyStationRepo companyStationRepo;
    private final ValidDisplayList validDisplayList;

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
                bus.getId(), departure, arrival, List.of(ScheduleStatus.OPEN)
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
        s.setStatus(ScheduleStatus.OPEN);
        s.setTotalSeats(totalSeats);
        s.setAvailableSeat(availableSeat);

        try {
            Schedule saved = scheduleRepo.save(s);
            return ApiResponse.success(mapToResp(saved), "Create schedule successfully");
        } catch (DataIntegrityViolationException e) {

            throw new HttpBadRequest("This bus already has a schedule at the same departure time");
        }
    }

    @Override
    public byte[] exportSchedulesExcel(LocalDate from, LocalDate to) {
        Assert.notNull(from, "from must not be null");
        Assert.notNull(to, "to must not be null");
        if (from.isAfter(to)) {
            throw new HttpBadRequest("Start date must be before or equal to end date");
        }

        if (from.isBefore(LocalDate.now().minusYears(1))) {
            throw new HttpBadRequest("Start date cannot be more than 1 year ago");
        }

        if (to.isAfter(LocalDate.now().plusYears(1))) {
            throw new HttpBadRequest("End date cannot be more than 1 year in the future");
        }

        if (Duration.between(from.atStartOfDay(), to.atTime(LocalTime.MAX)).toDays() > 365) {
            throw new HttpBadRequest("Export time range cannot exceed 365 days");
        }

        LocalDateTime start = from.atStartOfDay();
        LocalDateTime end = to.atTime(LocalTime.MAX);

        List<ExportScheduleRow> rows = scheduleRepo.findExportRows(start, end);

        if (rows.isEmpty()) {
            throw new NoSuchElementException("No data to export in the selected time range");
        }

        try (Workbook wb = new XSSFWorkbook(); ByteArrayOutputStream bos = new ByteArrayOutputStream()) {
            Sheet sheet = wb.createSheet("Schedules");

            CellStyle headerStyle = wb.createCellStyle();
            Font headerFont = wb.createFont();
            headerFont.setBold(true);
            headerStyle.setFont(headerFont);
            headerStyle.setAlignment(HorizontalAlignment.CENTER);

            CellStyle dateTimeStyle = wb.createCellStyle();
            CreationHelper helper = wb.getCreationHelper();
            // Excel datetime format
            short df = helper.createDataFormat().getFormat("yyyy-mm-dd hh:mm");
            dateTimeStyle.setDataFormat(df);

            Row header = sheet.createRow(0);
            String[] headers = {"Route", "Company", "Departure Time"};
            for (int i = 0; i < headers.length; i++) {
                Cell cell = header.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(headerStyle);
            }

            int r = 1;
            for (ExportScheduleRow item : rows) {
                Row row = sheet.createRow(r++);
                row.createCell(0).setCellValue(item.getRouteName());
                row.createCell(1).setCellValue(item.getCompanyName());

                Cell timeCell = row.createCell(2);
                // default uses system default zone
                ZonedDateTime zdt = item.getDepartureTime().atZone(ZoneId.systemDefault());
                timeCell.setCellValue(java.util.Date.from(zdt.toInstant()));
                timeCell.setCellStyle(dateTimeStyle);
            }

            sheet.createFreezePane(0, 1);
            for (int i = 0; i < headers.length; i++) sheet.autoSizeColumn(i);

            wb.write(bos);
            return bos.toByteArray();
        } catch (Exception e) {
            throw new RuntimeException("Excel export failed", e);
        }
    }

    @Override
    public ApiResponse<PaginationResponse<ScheduleResponseDTO>> listSchedule(
            int page, int size, String sort, String keyword, ScheduleStatus status) {

        validDisplayList.validPage(page, size, (int) routeRepo.count());
        String sortDir = (sort == null || sort.isBlank()) ? "asc" : sort.trim().toLowerCase();
        validDisplayList.validSort(sortDir);

        Sort sortSpec = sortDir.equals("desc")
                ? Sort.by("createdAt").descending()
                : Sort.by("createdAt").ascending();

        Pageable pageable = PageRequest.of(page, size, sortSpec);

        Page<Schedule> schedulesPage;
        boolean hasKeyword = keyword != null && !keyword.isBlank();
        String kw = hasKeyword ? keyword.trim() : null;
        if (isAdmin()) {
            if (status != null) {
                schedulesPage = scheduleRepo.findByStatusAndKeyword(status, kw, pageable);
            } else {
                schedulesPage = scheduleRepo.findByKeyword(kw, pageable);
            }
        } else {

            List<ScheduleStatus> allowedStatuses = List.of(ScheduleStatus.OPEN, ScheduleStatus.CLOSED);
            if (status != null) {
                if (!allowedStatuses.contains(status)) {
                    throw new HttpBadRequest("You cannot view schedules with status " + status);
                }
                schedulesPage = scheduleRepo.findByStatusAndKeyword(status, kw, pageable);
            } else {
                schedulesPage = scheduleRepo.findByStatusesAndKeyword(allowedStatuses, kw, pageable);
            }
        }

        List<ScheduleResponseDTO> items = schedulesPage.getContent()
                .stream()
                .map(this::mapToResp)
                .toList();

        PaginationDTO pagination = PaginationDTO.builder()
                .currentPage(page)
                .pageSize(size)
                .totalPages(schedulesPage.getTotalPages() == 0 ? 1 : schedulesPage.getTotalPages())
                .totalItems(schedulesPage.getTotalElements())
                .build();

        PaginationResponse<ScheduleResponseDTO> result = PaginationResponse.<ScheduleResponseDTO>builder()
                .items(items)
                .pagination(pagination)
                .build();

        return ApiResponse.success(result, "Schedule list");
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
