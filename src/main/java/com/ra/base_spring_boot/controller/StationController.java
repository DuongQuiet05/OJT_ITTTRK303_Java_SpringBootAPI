package com.ra.base_spring_boot.controller;
import com.ra.base_spring_boot.dto.req.PaginationDto;
import com.ra.base_spring_boot.dto.req.StationDto;
import com.ra.base_spring_boot.dto.resp.PaginationResponse;
import com.ra.base_spring_boot.model.entity.Station;
import com.ra.base_spring_boot.services.StationService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/stations")
public class StationController {

    @Autowired
    private StationService stationService;


    @GetMapping
    public ResponseEntity<PaginationResponse<StationDto>> getAllStations(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(required = false) String name,
            @RequestParam(defaultValue = "ASC") String direction
    ) {
        Page<StationDto> stationPage = stationService.findAll(page - 1, 5, name, "name", direction);

        PaginationDto paginationDto = new PaginationDto(
                stationPage.getNumber() + 1,
                stationPage.getSize(),
                stationPage.getTotalPages(),
                stationPage.getTotalElements()
        );

        PaginationResponse<StationDto> responseData = new PaginationResponse<>(
                stationPage.getContent(),
                paginationDto
        );

        return ResponseEntity.ok(responseData);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Station> getStationById(@PathVariable Long id) {
        return ResponseEntity.ok(stationService.findById(id));
    }

    @PostMapping
    public ResponseEntity<Station> createStation(@Valid @RequestBody StationDto stationDto) {
        return ResponseEntity.ok(stationService.save(stationDto));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Station> updateStation(@PathVariable Long id, @Valid @RequestBody StationDto stationDto) {
        return ResponseEntity.ok(stationService.update(id, stationDto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteStation(@PathVariable Long id) {
        stationService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
