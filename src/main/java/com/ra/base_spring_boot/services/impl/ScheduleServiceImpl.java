package com.ra.base_spring_boot.services.impl;

//@Service
//@RequiredArgsConstructor
//public class ScheduleServiceImpl implements ScheduleService {
//    private final RouteRepo routeRepo;
//    private final BusRepo busRepo;
//    private final ScheduleRepo scheduleRepo;
//    private final SeatRepo seatRepo;
//    private final BusStationRepo busStationRepo;
//
//    private static final long LEAD_MINUTES = 30;
//
//
//    @Override
//    @Transactional
//    public ApiResponse<ScheduleResponseDTO> create(CreateScheduleRequest req) {
//        Route route = routeRepo.findById(req.getRouteId())
//                .orElseThrow(() -> new HttpBadRequest("Route not found"));
//
//        Bus bus = busRepo.findById(req.getBusId())
//                .orElseThrow(() -> new HttpBadRequest("Bus not found"));
//
//        validArgs(route, bus);
//
//        // Time validation
//        LocalDateTime now = LocalDateTime.now();
//        LocalDateTime departure = req.getDepartureTime();
//        if (departure.isBefore(now.plusMinutes(LEAD_MINUTES))) {
//            throw new HttpBadRequest("Departure time must be at least " + LEAD_MINUTES + " minutes from now");
//        }
//        LocalDateTime arrival = departure.plusMinutes(route.getDuration());
//        if (!arrival.isAfter(departure)) {
//            throw new HttpBadRequest("Arrival time must be after departure time");
//        }
//
//        long diff = Duration.between(departure, arrival).toMinutes();
//        if (diff != route.getDuration()) {
//            throw new HttpBadRequest("Arrival time does not match route.duration");
//        }
//
//        boolean overlap = scheduleRepo.existsOverlap(
//                bus.getId(), departure, arrival, List.of(ScheduleStatus.AVAILABLE));
//        if (overlap) {
//            throw new HttpBadRequest("The bus has a conflicting schedule and departure time.");
//        }
//
//        long activeSeats = seatRepo.countByBus_IdAndStatusNot(bus.getId(), SeatStatus.DISABLED);
//        int totalSeats = Math.toIntExact(activeSeats);
//        int availableSeat = totalSeats;
//
//        Schedule s = new Schedule();
//        s.setRoute(route);
//        s.setBus(bus);
//        s.setDepartureTime(departure);
//        s.setArrivalTime(arrival);
//        s.setStatus(ScheduleStatus.AVAILABLE);
//        s.setTotalSeats(totalSeats);
//        s.setAvailableSeat(availableSeat);
//
//        try {
//            Schedule saved = scheduleRepo.save(s);
//            ScheduleResponseDTO dto = mapToResp(saved);
//            return ApiResponse.success(dto, "Create schedule successfully");
//        } catch (DataIntegrityViolationException e) {
//            throw new HttpBadRequest("The bus has a conflicting schedule and departure time.");
//        }
//    }
//    // helper ----------------------------------------
//    private ScheduleResponseDTO mapToResp(Schedule s) {
//        ScheduleResponseDTO dto = new ScheduleResponseDTO();
//        dto.setId(s.getId());
//        dto.setRouteId(s.getRoute().getId());
//        dto.setDepartureStationId(s.getRoute().getDepartureStation().getId());
//        dto.setDepartureStationName(s.getRoute().getDepartureStation().getName());
//        dto.setArrivalStationId(s.getRoute().getArrivalStation().getId());
//        dto.setArrivalStationName(s.getRoute().getArrivalStation().getName());
//
//        dto.setBusId(s.getBus().getId());
//        dto.setBusName(s.getBus().getName());
//        dto.setLicensePlate(s.getBus().getLicensePlate());
//        dto.setCompanyId(s.getBus().getCompany().getId());
//        dto.setCompanyName(s.getBus().getCompany().getCompanyName());
//
//        dto.setDepartureTime(s.getDepartureTime());
//        dto.setArrivalTime(s.getArrivalTime());
//        dto.setDuration(s.getRoute().getDuration());
//        dto.setDistance(s.getRoute().getDistance());
//        dto.setRoutePrice(s.getRoute().getPrice());
//
//        dto.setTotalSeats(s.getTotalSeats());
//        dto.setAvailableSeat(s.getAvailableSeat());
//        dto.setStatus(s.getStatus());
//        return dto;
//    }
//
//    private void validArgs(Route route, Bus bus) {
//        // Validate status
//        if (route.getStatus() != RouteStatus.ENABLED) {
//            throw new HttpBadRequest("Route is not active");
//        }
//        if (bus.getStatus() != BusStatus.ENABLED) {
//            throw new HttpBadRequest("Bus is not active");
//        }
//        BusCompany company = bus.getCompany();
//        if (company == null || company.getStatus() != BusCompanyStatus.ENABLED) {
//            throw new HttpBadRequest("Bus Company is not active");
//        }
//        Station depStation = route.getDepartureStation();
//        Station arrStation = route.getArrivalStation();
//        if (depStation.getStatus() != StationStatus.ENABLED
//                || arrStation.getStatus() != StationStatus.ENABLED) {
//            throw new HttpBadRequest("Station is not active");
//        }
//
//        // xe đó có phục vụ bến trong lịch trình không
//        boolean serveDep = busStationRepo.existsByBus_IdAndStation_Id(bus.getId(), depStation.getId());
//        boolean serveArr = busStationRepo.existsByBus_IdAndStation_Id(bus.getId(), arrStation.getId());
//        if (!serveDep || !serveArr) {
//            throw new HttpBadRequest("Bus does not serve one of the route's stations");
//        }
//    }
//
//}
