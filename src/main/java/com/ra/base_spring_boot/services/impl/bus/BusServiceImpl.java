package com.ra.base_spring_boot.services.impl.bus;

import com.ra.base_spring_boot.dto.request.bus.CreateBusRequest;
import com.ra.base_spring_boot.dto.response.ApiResponse;
import com.ra.base_spring_boot.dto.response.bus.BusResponseDTO;
import com.ra.base_spring_boot.exception.HttpBadRequest;
import com.ra.base_spring_boot.model.entity.Bus;
import com.ra.base_spring_boot.model.entity.BusCompany;
import com.ra.base_spring_boot.model.entity.Seat;
import com.ra.base_spring_boot.model.enums.AutoGenerateSeats;
import com.ra.base_spring_boot.model.enums.BusStatus;
import com.ra.base_spring_boot.model.enums.SeatStatus;
import com.ra.base_spring_boot.model.enums.SeatType;
import com.ra.base_spring_boot.repository.bus.BusCompanyRepo;
import com.ra.base_spring_boot.repository.bus.BusRepo;
import com.ra.base_spring_boot.repository.seat.SeatRepo;
import com.ra.base_spring_boot.services.BusService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;

@Service
@RequiredArgsConstructor
public class BusServiceImpl implements BusService {
    private final BusRepo busRepo;
    private final BusCompanyRepo busCompanyRepo;
    private final SeatRepo seatRepo;

    @Override
    @Transactional
    public ApiResponse<BusResponseDTO> createBus(CreateBusRequest request) {
        String name = request.getName().trim().replaceAll("\\s+", " ");
        String license = request.getLicensePlate().trim().toUpperCase();

        BusCompany company = busCompanyRepo.findById(request.getCompanyId())
                .orElseThrow(() -> new NoSuchElementException("Bus company not found"));

        if (busRepo.existsByLicensePlateIgnoreCase(license)) {
            throw new HttpBadRequest("License plate already exists");
        }

        //  Tên bus unique trong cùng company
        if (busRepo.existsByCompany_IdAndNameIgnoreCase(company.getId(), name)) {
            throw new HttpBadRequest("Bus name already exists in this company");
        }

        Bus bus = new Bus();
        bus.setName(name);
        bus.setCompany(company);
        bus.setDescriptions(
                (request.getDescriptions() == null || request.getDescriptions().isBlank())
                        ? "Chưa có mô tả."
                        : request.getDescriptions().trim()
        );
        bus.setLicensePlate(license);
        bus.setCapacity(request.getCapacity());
        bus.setStatus(BusStatus.ENABLED);

        bus = busRepo.save(bus);

        // Auto-gen ghế
        String autoFlag = request.getAutoGenerateSeats().trim().toUpperCase();
        if (!autoFlag.equals("ON") && !autoFlag.equals("OFF")) {
            throw new HttpBadRequest("autoGenerateSeats must be ON or OFF");
        }

        if (autoFlag.equals("ON")) {
            generateSeatsLinear(bus, request.getCapacity());
        }

        return ApiResponse.success(mapToResponse(bus), "Create bus successfully");
    }

    // helper ---------------------------------------------------------------------------------

    @Transactional
    protected void generateSeatsLinear(Bus bus, int capacity) {
        if (seatRepo.existsByBus_Id(bus.getId())) return;

        List<Seat> seats = new ArrayList<>(capacity);
        for (int i = 1; i <= capacity; i++) {
            Seat s = new Seat();
            s.setBus(bus);
            s.setSeatNumberName("S" + i);
            s.setSeatType(SeatType.STANDARD);
            s.setStatus(SeatStatus.AVAILABLE);
            s.setPriceForSeatType(100.0);
            seats.add(s);
        }

        seatRepo.saveAll(seats);

        // Validate đủ số ghế
        long count = seatRepo.countByBus_Id(bus.getId());
        if (count != capacity) {
            throw new RuntimeException("Generated seats mismatch capacity");
        }
    }

    private BusResponseDTO mapToResponse(Bus bus) {
        return BusResponseDTO.builder()
                .id(bus.getId())
                .name(bus.getName())
                .companyName(bus.getCompany().getCompanyName())
                .descriptions(bus.getDescriptions())
                .licensePlate(bus.getLicensePlate())
                .capacity(bus.getCapacity())
                .status(bus.getStatus())
                .createdAt(bus.getCreatedAt())
                .updatedAt(bus.getUpdatedAt())
                .build();
    }



}
