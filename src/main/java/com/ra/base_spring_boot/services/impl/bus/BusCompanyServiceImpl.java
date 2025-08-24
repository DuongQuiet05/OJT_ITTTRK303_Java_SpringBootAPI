package com.ra.base_spring_boot.services.impl.bus;

import com.ra.base_spring_boot.dto.request.company.CreateBusCompanyRequest;
import com.ra.base_spring_boot.dto.request.company.UpdateBusCompanyRequest;
import com.ra.base_spring_boot.dto.response.ApiResponse;
import com.ra.base_spring_boot.dto.response.bus.BusCompanyResponseDTO;
import com.ra.base_spring_boot.exception.HttpBadRequest;
import com.ra.base_spring_boot.model.entity.BusCompany;
import com.ra.base_spring_boot.model.enums.BusCompanyStatus;
import com.ra.base_spring_boot.repository.bus.BusCompanyRepo;
import com.ra.base_spring_boot.services.BusCompanyService;
import com.ra.base_spring_boot.validate.ValidImage;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.NoSuchElementException;

@Service
@RequiredArgsConstructor
public class BusCompanyServiceImpl implements BusCompanyService {
    private final BusCompanyRepo busCompanyRepo;
    private final ValidImage validImage;

    @Override
    public ApiResponse<BusCompanyResponseDTO> createBusCompany(CreateBusCompanyRequest req) {
        if(busCompanyRepo.existsByCompanyName(req.getCompanyName())) throw new HttpBadRequest("Company name already exists!");

        BusCompany busCompany = buildBusCompany(req);
        BusCompany saved = busCompanyRepo.save(busCompany);

        return ApiResponse.success(mapToResp(saved),"Create station successfully");
    }

    @Transactional
    @Override
    public ApiResponse<BusCompanyResponseDTO> updateBusCompany(Integer id, UpdateBusCompanyRequest req) {
        BusCompany entity = busCompanyRepo.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Bus company not found"));

        if (req.getCompanyName() != null && !req.getCompanyName().isBlank()) {
            String newName = req.getCompanyName().trim();
            if (busCompanyRepo.existsByCompanyNameAndIdNot(newName, id)) throw new HttpBadRequest("Company name already exists!");
            entity.setCompanyName(newName);
        }

        if (req.getDescriptions() != null) {
            entity.setDescriptions(req.getDescriptions());
        }

        if (req.getImage() != null && !req.getImage().isEmpty()) {
            String allowedFiles = "image/jpeg,image/png,image/jpg";
            long allowedSize = 2L * 1024 * 1024;
            String url = validImage.validAndUploadImage(req.getImage(), allowedSize, allowedFiles);
            entity.setImage(url);
        }

        entity.setUpdatedAt(LocalDateTime.now());
        BusCompany saved = busCompanyRepo.save(entity);

        return ApiResponse.success(mapToResp(saved), "Bus company updated successfully");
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

    private BusCompanyResponseDTO mapToResp(BusCompany entity) {
        return BusCompanyResponseDTO.builder()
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
