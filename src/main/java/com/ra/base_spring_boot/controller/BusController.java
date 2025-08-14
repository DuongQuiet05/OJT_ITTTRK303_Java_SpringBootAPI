package com.ra.base_spring_boot.controller;

import com.ra.base_spring_boot.dto.req.BusCreateRequest;
import com.ra.base_spring_boot.dto.req.BusUpdateRequest;
import com.ra.base_spring_boot.dto.resp.BusDTO;
import com.ra.base_spring_boot.dto.resp.PaginationResponse;
import com.ra.base_spring_boot.dto.resp.ApiResponse;
import com.ra.base_spring_boot.service.BusService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/buses")
@RequiredArgsConstructor
public class BusController {
    private final BusService busService;

    @GetMapping
    public ApiResponse<PaginationResponse<BusDTO>> getAll(@RequestParam(defaultValue = "") String search,
                              @RequestParam(defaultValue = "0") int page,
                              @RequestParam(defaultValue = "10") int size,
                              @RequestParam(defaultValue = "id,asc") String[] sort) {
        Sort.Direction direction = sort[1].equalsIgnoreCase("desc") ? Sort.Direction.DESC : Sort.Direction.ASC;
        Pageable pageable = PageRequest.of(page, size, Sort.by(direction, sort[0]));
        PaginationResponse<BusDTO> data = busService.getAll(search, pageable);
        return ApiResponse.success(data, "Lấy danh sách thành công");
    }

    @GetMapping("/{id}")
    public ApiResponse<BusDTO> getById(@PathVariable Long id) {
        BusDTO data = busService.getById(id);
        return ApiResponse.success(data, "Lấy chi tiết xe thành công");
    }

    @PostMapping
    public ApiResponse<BusDTO> create(@Valid @RequestBody BusCreateRequest request) {
        BusDTO data = busService.create(request);
        return ApiResponse.success(data, "Thêm mới xe thành công");
    }

    @PutMapping("/{id}")
    public ApiResponse<BusDTO> update(@PathVariable Long id, @Valid @RequestBody BusUpdateRequest request) {
        BusDTO data = busService.update(id, request);
        return ApiResponse.success(data, "Cập nhật xe thành công");
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        busService.softDelete(id);
        return ApiResponse.success(null, "Xóa xe thành công");
    }
}
