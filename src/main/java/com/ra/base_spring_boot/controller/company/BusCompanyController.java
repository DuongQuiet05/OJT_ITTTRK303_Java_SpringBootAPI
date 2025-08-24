package com.ra.base_spring_boot.controller.company;

import com.ra.base_spring_boot.dto.request.CreateBusCompanyRequest;
import com.ra.base_spring_boot.dto.response.ApiResponse;
import com.ra.base_spring_boot.dto.response.company.BusCompanyResponse;
import com.ra.base_spring_boot.services.BusCompanyService;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/bus-companies")
@RequiredArgsConstructor
public class BusCompanyController {
    private final BusCompanyService busCompanyService;

    @Operation(summary = "Create new bus company")
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE, path = "/create")
    public ResponseEntity<ApiResponse<BusCompanyResponse>> createBusCompany(
            @RequestPart("companyName") String companyName,
            @RequestPart("descriptions") String descriptions,
            @RequestPart(value = "image") MultipartFile image
    ) {
        CreateBusCompanyRequest req = new CreateBusCompanyRequest();
        req.setCompanyName(companyName);
        req.setDescriptions(descriptions);
        req.setImage(image);

        ApiResponse<BusCompanyResponse> res = busCompanyService.createBusCompany(req);
        return ResponseEntity.status(HttpStatus.CREATED).body(res);
    }

}
