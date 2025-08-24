package com.ra.base_spring_boot.services.impl;

import com.ra.base_spring_boot.dto.request.CreateBusCompanyRequest;
import com.ra.base_spring_boot.dto.response.ApiResponse;
import com.ra.base_spring_boot.dto.response.company.BusCompanyResponse;
import com.ra.base_spring_boot.exception.HttpBadRequest;
import com.ra.base_spring_boot.model.entity.BusCompany;
import com.ra.base_spring_boot.model.enums.BusCompanyStatus;
import com.ra.base_spring_boot.repository.company.BusCompanyRepo;
import com.ra.base_spring_boot.services.BusCompanyService;
import com.ra.base_spring_boot.validate.ValidImage;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class BusCompanyServiceImpl implements BusCompanyService {
    private final BusCompanyRepo busCompanyRepo;
    private final ValidImage validImage;

    @Override
    public ApiResponse<BusCompanyResponse> createBusCompany(CreateBusCompanyRequest req) {
        if(busCompanyRepo.existsByCompanyName(req.getCompanyName())) throw new HttpBadRequest("Company name already exists!");

        BusCompany busCompany = buildBusCompany(req);
        BusCompany saved = busCompanyRepo.save(busCompany);

        return ApiResponse.success(mapToResp(saved),"Create station successfully");
    }

    // helper ---------------------------------------------------------------
    private BusCompany buildBusCompany (CreateBusCompanyRequest request){
        String allowedFiles = "image/jpeg,image/png,image/jpg";
        long allowedSize = 2L * 1024 * 1024;
        String url = validImage.validAndUploadImage(request.getImage(),allowedSize , allowedFiles);

        return BusCompany.builder()
                .companyName(request.getCompanyName())
                .image(url)
                .descriptions(request.getDescriptions())
                .status(BusCompanyStatus.ENABLED)
                .build();
    }

    private BusCompanyResponse mapToResp(BusCompany entity) {
        return BusCompanyResponse.builder()
                .id(entity.getId())
                .companyName(entity.getCompanyName())
                .image(entity.getImage())
                .descriptions(entity.getDescriptions())
                .status(entity.getStatus())
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt())
                .build();
    }

}
