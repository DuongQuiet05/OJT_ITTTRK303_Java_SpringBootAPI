package com.ra.base_spring_boot.controller.schedule;

import com.ra.base_spring_boot.dto.request.schedule.CreateScheduleRequest;
import com.ra.base_spring_boot.dto.response.ApiResponse;
import com.ra.base_spring_boot.dto.response.schedule.ScheduleResponseDTO;
import com.ra.base_spring_boot.services.ScheduleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

//@RestController
//@RequiredArgsConstructor
//@RequestMapping("/api/schedules")
//@Tag(name = "Schedule")
//public class ScheduleController {
//
//    private final ScheduleService scheduleService;
//
//    @Operation(summary = "Create new schedule (admin)")
//    @PostMapping("/create")
//    public ResponseEntity<ApiResponse<ScheduleResponseDTO>> create(
//            @Valid @RequestBody CreateScheduleRequest req) {
//        return ResponseEntity.ok(scheduleService.create(req));
//    }
//
//}