package com.ra.base_spring_boot.controller.banner;

import com.ra.base_spring_boot.dto.request.banner.CreateBannerRequest;
import com.ra.base_spring_boot.dto.response.ApiResponse;
import com.ra.base_spring_boot.dto.response.banner.BannerResponseDTO;
import com.ra.base_spring_boot.services.BannerService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/banners")
@RequiredArgsConstructor
@Tag(name = "Banner")
public class BannerController {

    private final BannerService bannerService;

    @Operation(summary = "Create new banner (admin)")
    @PostMapping(value = "/create", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponse<BannerResponseDTO>> createBanner(
            @RequestPart(value = "position") String position,
            @RequestPart("image") MultipartFile image
    ) {
        CreateBannerRequest req = CreateBannerRequest
                .builder()
                .position(position)
                .image(image)
                .build();

        ApiResponse<BannerResponseDTO> res = bannerService.createBanner(req);
        return ResponseEntity.status(HttpStatus.CREATED).body(res);
    }
}