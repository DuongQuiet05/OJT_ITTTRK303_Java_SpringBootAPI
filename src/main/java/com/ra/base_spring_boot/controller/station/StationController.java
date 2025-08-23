package com.ra.base_spring_boot.controller.station;

import com.ra.base_spring_boot.dto.request.CreateStationRequest;
import com.ra.base_spring_boot.dto.response.ApiResponse;
import com.ra.base_spring_boot.dto.response.station.StationResponseDTO;
import com.ra.base_spring_boot.services.StationService;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("api/stations")
@RequiredArgsConstructor
public class StationController {
    private final StationService stationService;

    @Operation(summary = "Create new station")
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponse<StationResponseDTO>> createStation(
            @RequestPart("name") String name,
            @RequestPart("descriptions") String descriptions,
            @RequestPart("location") String location,
            @RequestPart(value = "file", required = false) MultipartFile file,
            @RequestPart(value = "wallPaperFile", required = false) MultipartFile wallPaperFile
    ) {
        CreateStationRequest dto = CreateStationRequest.builder()
                .name(name)
                .descriptions(descriptions)
                .location(location)
                .file(file)
                .wallPaperFile(wallPaperFile)
                .build();

        ApiResponse<StationResponseDTO> res = stationService.createStation(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(res);
    }




}
