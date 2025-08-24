package com.ra.base_spring_boot.controller.bus;

import com.ra.base_spring_boot.dto.request.bus.CreateBusRequest;
import com.ra.base_spring_boot.dto.response.ApiResponse;
import com.ra.base_spring_boot.dto.response.bus.BusResponseDTO;
import com.ra.base_spring_boot.services.BusService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/buses")
@RequiredArgsConstructor
@Tag(name = "Bus (admin)")
public class BusController {
    private final BusService busService;

    @Operation(summary = "Create new bus")
    @PostMapping
    public ResponseEntity<ApiResponse<BusResponseDTO>> createBus(
            @Valid @RequestBody CreateBusRequest request
    ) {
        ApiResponse<BusResponseDTO> res = busService.createBus(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(res);
    }
}
