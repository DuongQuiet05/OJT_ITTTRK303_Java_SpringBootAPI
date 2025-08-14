package com.ra.base_spring_boot.controller;

import com.ra.base_spring_boot.dto.req.ScheduleRequestDTO;
import com.ra.base_spring_boot.dto.resp.PaginationResponse;
import com.ra.base_spring_boot.dto.resp.ScheduleResponseDTO;
import com.ra.base_spring_boot.services.ScheduleService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;

@RestController
@RequestMapping("/api/schedules")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
@Slf4j
public class ScheduleController {

    private final ScheduleService scheduleService;

    @GetMapping
    public ResponseEntity<PaginationResponse<ScheduleResponseDTO>> getAllSchedules(
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir
    ) {
        try {
            Sort sort = sortDir.equalsIgnoreCase("asc") ?
                    Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
            Pageable pageable = PageRequest.of(page, size, sort);

            PaginationResponse<ScheduleResponseDTO> schedules = scheduleService.getAllSchedules(search, pageable);

            // Debug log để kiểm tra
            log.info("Pagination info - Current page: {}, Page size: {}, Total pages: {}, Total items: {}",
                    schedules.getPagination().getCurrentPage(),
                    schedules.getPagination().getPageSize(),
                    schedules.getPagination().getTotalPages(),
                    schedules.getPagination().getTotalItems());

            return ResponseEntity.ok(schedules);
        } catch (Exception e) {
            log.error("Error in getAllSchedules: ", e);

            // Trả về empty response thay vì null body
            PaginationResponse<ScheduleResponseDTO> emptyResponse = new PaginationResponse<>();
            emptyResponse.setItems(java.util.Collections.emptyList());

            PaginationResponse.Pagination pagination = new PaginationResponse.Pagination();
            pagination.setCurrentPage(0);
            pagination.setPageSize(size);
            pagination.setTotalPages(0);
            pagination.setTotalItems(0);
            emptyResponse.setPagination(pagination);

            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(emptyResponse);
        }
    }

    @PostMapping
    public ResponseEntity<ScheduleResponseDTO> createSchedule(@Valid @RequestBody ScheduleRequestDTO dto) {
        try {
            ScheduleResponseDTO schedule = scheduleService.createSchedule(dto);
            return ResponseEntity.status(HttpStatus.CREATED).body(schedule);
        } catch (RuntimeException e) {
            log.error("Runtime error in createSchedule: ", e);
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        } catch (Exception e) {
            log.error("Error in createSchedule: ", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<ScheduleResponseDTO> updateSchedule(
            @PathVariable Integer id,
            @Valid @RequestBody ScheduleRequestDTO dto) {
        try {
            ScheduleResponseDTO schedule = scheduleService.updateSchedule(id, dto);
            return ResponseEntity.ok(schedule);
        } catch (RuntimeException e) {
            log.error("Runtime error in updateSchedule: ", e);
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        } catch (Exception e) {
            log.error("Error in updateSchedule: ", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<PaginationResponse<ScheduleResponseDTO>> getScheduleById(@PathVariable Integer id) {
        try {
            ScheduleResponseDTO schedule = scheduleService.getScheduleById(id);
            PaginationResponse<ScheduleResponseDTO> response = new PaginationResponse<>();

            // Set items với 1 element
            response.setItems(Arrays.asList(schedule));

            // Set pagination info cho 1 item
            PaginationResponse.Pagination pagination = new PaginationResponse.Pagination();
            pagination.setCurrentPage(0);
            pagination.setPageSize(1);
            pagination.setTotalPages(1);
            pagination.setTotalItems(1);
            response.setPagination(pagination);

            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            log.error("Runtime error in getScheduleById: ", e);
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        } catch (Exception e) {
            log.error("Error in getScheduleById: ", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteSchedule(@PathVariable Integer id) {
        try {
            scheduleService.deleteSchedule(id);
            return ResponseEntity.noContent().build();
        } catch (RuntimeException e) {
            log.error("Runtime error in deleteSchedule: ", e);
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        } catch (Exception e) {
            log.error("Error in deleteSchedule: ", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
}