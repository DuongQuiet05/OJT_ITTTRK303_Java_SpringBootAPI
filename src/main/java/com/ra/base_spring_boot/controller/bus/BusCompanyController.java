package com.ra.base_spring_boot.controller.bus;

import com.ra.base_spring_boot.dto.request.company.CreateBusCompanyRequest;
import com.ra.base_spring_boot.dto.request.company.UpdateBusCompanyRequest;
import com.ra.base_spring_boot.dto.response.ApiResponse;
import com.ra.base_spring_boot.dto.response.bus.BusCompanyResponseDTO;
import com.ra.base_spring_boot.dto.response.page.PaginationResponse;
import com.ra.base_spring_boot.model.enums.BusCompanyStatus;
import com.ra.base_spring_boot.services.BusCompanyService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/bus-companies")
@RequiredArgsConstructor
@Tag(name = "Bus Company ")
public class BusCompanyController {
    private final BusCompanyService busCompanyService;

    @Operation(summary = "Create new bus company (admin)")
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE, value = "/create")
    public ResponseEntity<ApiResponse<BusCompanyResponseDTO>> createBusCompany(
            @RequestPart("companyName") String companyName,
            @RequestPart("descriptions") String descriptions,
            @RequestPart(value = "image") MultipartFile image
    ) {
        CreateBusCompanyRequest req = new CreateBusCompanyRequest();
        req.setCompanyName(companyName);
        req.setDescriptions(descriptions);
        req.setImage(image);

        ApiResponse<BusCompanyResponseDTO> res = busCompanyService.createBusCompany(req);
        return ResponseEntity.status(HttpStatus.CREATED).body(res);
    }


    @Operation(summary = "Update bus company (admin)")
    @PutMapping(value = "update/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponse<BusCompanyResponseDTO>> updateBusCompany(
            @PathVariable Integer id,
            @RequestPart(value = "companyName") String companyName,
            @RequestPart(value = "descriptions", required = false) String descriptions,
            @RequestPart(value = "image", required = false) MultipartFile image
    ) {
        UpdateBusCompanyRequest req = UpdateBusCompanyRequest.builder()
                .companyName(companyName)
                .descriptions(descriptions)
                .image(image)
                .build();

        ApiResponse<BusCompanyResponseDTO> res = busCompanyService.updateBusCompany(id, req);
        return ResponseEntity.ok(res);
    }


    @Operation(summary = "List bus companies")
    @GetMapping
    public ApiResponse<PaginationResponse<BusCompanyResponseDTO>> listBusCompanies(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "asc") String sort,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false, defaultValue = "ENABLED") BusCompanyStatus status
    ) {
        return busCompanyService.listBusCompanies(page, size, sort, keyword, status);
    }


    @Operation(summary = "Detail bus company")
    @GetMapping("/detail/{id}")
    public ApiResponse<BusCompanyResponseDTO> getBusCompanyById(@PathVariable Integer id) {
        return busCompanyService.getBusCompanyById(id);
    }

}
