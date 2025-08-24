package com.ra.base_spring_boot.services.impl;

import com.ra.base_spring_boot.dto.request.banner.CreateBannerRequest;
import com.ra.base_spring_boot.dto.response.ApiResponse;
import com.ra.base_spring_boot.dto.response.banner.BannerResponseDTO;
import com.ra.base_spring_boot.exception.HttpBadRequest;
import com.ra.base_spring_boot.model.entity.Banner;
import com.ra.base_spring_boot.repository.banner.BannerRepo;
import com.ra.base_spring_boot.services.BannerService;
import com.ra.base_spring_boot.validate.ValidImage;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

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
