package com.ra.base_spring_boot.services.impl;

import com.ra.base_spring_boot.dto.request.banner.CreateBannerRequest;
import com.ra.base_spring_boot.dto.request.banner.UpdateBannerRequest;
import com.ra.base_spring_boot.dto.response.ApiResponse;
import com.ra.base_spring_boot.dto.response.banner.BannerResponseDTO;
import com.ra.base_spring_boot.exception.HttpBadRequest;
import com.ra.base_spring_boot.model.entity.Banner;
import com.ra.base_spring_boot.repository.banner.BannerRepo;
import com.ra.base_spring_boot.services.BannerService;
import com.ra.base_spring_boot.validate.ValidImage;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.NoSuchElementException;

@Service
@RequiredArgsConstructor
public class BannerServiceImpl implements BannerService {
    private final ValidImage validImage;
    private final BannerRepo bannerRepo;

    @Override
    public ApiResponse<BannerResponseDTO> createBanner(CreateBannerRequest request) {
        if(bannerRepo.existsByPosition(request.getPosition())) throw new HttpBadRequest("Position in app already exist!");
        Banner banner = buildBanner(request);
        Banner saved = bannerRepo.save(banner);
        return ApiResponse.success(mapToResponse(saved),"Create station successfully");

    }


    @Transactional
    @Override
    public ApiResponse<BannerResponseDTO> updateBanner(Integer id, UpdateBannerRequest req) {
        Banner entity = bannerRepo.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Banner not found"));

        if (req.getPosition() != null && !req.getPosition().isBlank()) {
            String newPos = req.getPosition().trim();
            if (bannerRepo.existsByPositionAndIdNot(newPos, id)) {
                throw new HttpBadRequest("Position in app already exist!");
            }
            entity.setPosition(newPos);
        }

        if (req.getImage() != null && !req.getImage().isEmpty()) {
            String allowedFiles = "image/jpeg,image/png,image/jpg";
            long allowedSize = 2L * 1024 * 1024; // 2MB
            String url = validImage.validAndUploadImage(req.getImage(), allowedSize, allowedFiles);
            entity.setBannerUrl(url);
        }

        entity.setUpdatedAt(LocalDateTime.now());

        Banner saved = bannerRepo.save(entity);
        return ApiResponse.success(mapToResponse(saved), "Banner updated successfully");
    }


    @Transactional
    @Override
    public ApiResponse<Void> deleteBanner(Integer id) {
        Banner banner = bannerRepo.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Banner not found"));
        bannerRepo.delete(banner);
        return ApiResponse.success(null, "Banner deleted successfully");
    }

    //helper ------------------------
    private Banner buildBanner (CreateBannerRequest request){
        String allowedFiles = "image/jpeg,image/png,image/jpg";
        long allowedSize = 2L * 1024 * 1024;
        String url = validImage.validAndUploadImage(request.getImage(),allowedSize , allowedFiles);

        return Banner.builder()
                .bannerUrl(url)
                .position(request.getPosition())
                .build();
    }

    private BannerResponseDTO mapToResponse (Banner banner){
        BannerResponseDTO dto = new BannerResponseDTO();
        dto.setId(banner.getId());
        dto.setBannerUrl(banner.getBannerUrl());
        dto.setPosition(banner.getPosition());
        dto.setCreatedAt(banner.getCreatedAt());
        dto.setUpdatedAt(banner.getUpdatedAt());
        return dto;
    }
}
