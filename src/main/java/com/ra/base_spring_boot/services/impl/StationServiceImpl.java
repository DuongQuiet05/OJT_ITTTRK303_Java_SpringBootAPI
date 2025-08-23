package com.ra.base_spring_boot.services.impl;

import com.ra.base_spring_boot.cloudinary.CloudinaryService;
import com.ra.base_spring_boot.dto.request.CreateStationRequest;
import com.ra.base_spring_boot.dto.response.ApiResponse;
import com.ra.base_spring_boot.dto.response.station.StationResponseDTO;
import com.ra.base_spring_boot.exception.HttpBadRequest;
import com.ra.base_spring_boot.model.entity.Station;
import com.ra.base_spring_boot.model.enums.StationStatus;
import com.ra.base_spring_boot.repository.station.StationRepo;
import com.ra.base_spring_boot.services.StationService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.NoSuchElementException;

@Service
@RequiredArgsConstructor
public class StationServiceImpl implements StationService {
    private final CloudinaryService cloudinaryService;
    private final StationRepo stationRepo;

    @Override
    public ApiResponse<StationResponseDTO> createStation(CreateStationRequest stationDto) {
        if (stationRepo.existsByName(stationDto.getName())) {
            throw new HttpBadRequest("The bus station name already exists !");
        }

        String imgURL = uploadImage(stationDto.getFile());
        String wallpaperURL = uploadImage(stationDto.getWallPaperFile());

        Station station = Station.builder()
                .name(stationDto.getName())
                .image(imgURL)
                .wallpaper(wallpaperURL)
                .descriptions(stationDto.getDescriptions())
                .location(stationDto.getLocation())
                .status(StationStatus.ENABLED)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        Station saved = stationRepo.save(station);

        StationResponseDTO dto = mapToDto(saved);

        return ApiResponse.success(
                dto,
                "Create station successfully"
        );
    }

    // helper--------------------
    private String uploadImage(MultipartFile file) {
        if (file == null || file.isEmpty()) throw new HttpBadRequest("File cannot be empty!");

        long maxSize = 2 * 1024 * 1024; // 2MB
        if (file.getSize() > maxSize) throw new HttpBadRequest("File size must not exceed 2MB!");


        // Validate định dạng
        String contentType = file.getContentType();
        if (contentType == null ||
                !(contentType.equalsIgnoreCase("image/jpeg") ||
                        contentType.equalsIgnoreCase("image/png") ||
                        contentType.equalsIgnoreCase("image/jpg"))) {
            throw new HttpBadRequest("Invalid file type! Only JPG and PNG are allowed.");
        }

        try {
            return cloudinaryService.uploadFile(file);
        } catch (IOException e) {
            throw new RuntimeException("Failed to upload file", e);
        }
    }

    private StationResponseDTO mapToDto(Station station) {
        return StationResponseDTO.builder()
                .name(station.getName())
                .image(station.getImage())
                .wallpaper(station.getWallpaper())
                .descriptions(station.getDescriptions())
                .location(station.getLocation())
                .status(station.getStatus())
                .createdAt(station.getCreatedAt())
                .updatedAt(station.getUpdatedAt())
                .build();
    }

}
