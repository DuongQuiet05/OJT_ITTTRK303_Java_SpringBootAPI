package com.ra.base_spring_boot.controller;

import com.ra.base_spring_boot.dto.req.BusCompanyReq;
import com.ra.base_spring_boot.dto.resp.ApiResponse;
import com.ra.base_spring_boot.dto.resp.BusCompanyResp;
import com.ra.base_spring_boot.dto.resp.PaginationResponse;
import com.ra.base_spring_boot.services.BusCompanyService;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/bus-companies")
@RequiredArgsConstructor
public class BusCompanyController {

    private final BusCompanyService service;

    @Operation(summary = "Lấy danh sách nhà xe (phân trang & tìm kiếm)")
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','USER','MODERATOR')")
    public ApiResponse<PaginationResponse<BusCompanyResp>> getAll(
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        PaginationResponse<BusCompanyResp> result = service.getAll(search, PageRequest.of(page, size));
        return ApiResponse.success(result, "Lấy danh sách nhà xe thành công");
    }

    @Operation(summary = "Lấy chi tiết nhà xe theo ID")
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','USER','MODERATOR')")
    public ApiResponse<BusCompanyResp> getById(@PathVariable Integer id) {
        return service.getById(id)
                .map(busCompany -> ApiResponse.success(busCompany, "Lấy chi tiết thành công"))
                .orElse(ApiResponse.fail("Không tìm thấy nhà xe", List.of("ID không tồn tại")));
    }

    @Operation(summary = "Thêm nhà xe mới")
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<BusCompanyResp> create(@Valid @RequestBody BusCompanyReq req) {
        BusCompanyResp created = service.create(req);
        return ApiResponse.success(created, "Thêm nhà xe thành công");
    }

    @Operation(summary = "Cập nhật nhà xe")
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<BusCompanyResp> update(@PathVariable Integer id, @Valid @RequestBody BusCompanyReq req) {
        return service.update(id, req)
                .map(updated -> ApiResponse.success(updated, "Cập nhật thành công"))
                .orElse(ApiResponse.fail("Không tìm thấy nhà xe", List.of("ID không tồn tại")));
    }

    @Operation(summary = "Xóa nhà xe.")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<Void> delete(@PathVariable Integer id) {
        if (service.delete(id)) {
            return ApiResponse.success(null, "Xóa nhà xe thành công");
        }
        return ApiResponse.fail("Xóa thất bại", List.of("ID không tồn tại"));
    }
}
