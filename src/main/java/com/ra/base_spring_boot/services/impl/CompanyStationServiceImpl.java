package com.ra.base_spring_boot.services.impl;

import com.ra.base_spring_boot.dto.response.ApiResponse;
import com.ra.base_spring_boot.dto.response.company_station.CompanyStationItemDTO;
import com.ra.base_spring_boot.dto.response.company_station.CompanyStationMutationDTO;
import com.ra.base_spring_boot.dto.request.company.RegisterCompanyStationRequest;
import com.ra.base_spring_boot.dto.response.page.PaginationDTO;
import com.ra.base_spring_boot.dto.response.page.PaginationResponse;
import com.ra.base_spring_boot.exception.HttpBadRequest;
import com.ra.base_spring_boot.model.entity.BusCompany;
import com.ra.base_spring_boot.model.entity.Station;
import com.ra.base_spring_boot.model.entity.ids.CompanyStationId;
import com.ra.base_spring_boot.model.entity.weeks.CompanyStation;
import com.ra.base_spring_boot.model.enums.BusCompanyStatus;
import com.ra.base_spring_boot.model.enums.StationStatus;
import com.ra.base_spring_boot.repository.bus.BusCompanyRepo;
import com.ra.base_spring_boot.repository.bus.BusCompanyStationRepo;
import com.ra.base_spring_boot.repository.station.StationRepo;
import com.ra.base_spring_boot.services.CompanyStationService;
import com.ra.base_spring_boot.validate.ValidDisplayList;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.NoSuchElementException;

@Service
@RequiredArgsConstructor
public class CompanyStationServiceImpl implements CompanyStationService {

    private final BusCompanyRepo busCompanyRepo;
    private final StationRepo stationRepo;
    private final ValidDisplayList validDisplayList;
    private final BusCompanyStationRepo companyStationRepo;

    @Override
    @Transactional
    public ApiResponse<PaginationResponse<CompanyStationItemDTO>> listCompaniesByStation(
            Integer stationId,
            int page, int size, String sort,
            String keyword, BusCompanyStatus status
    ) {
        Station st = stationRepo.findById(stationId)
                .orElseThrow(() -> new NoSuchElementException("Station not found"));

        if (page < 0 || size <= 0) throw new HttpBadRequest("Invalid page/size");

        String sortDir = (sort == null || sort.isBlank()) ? "asc" : sort.trim().toLowerCase();
        if (!sortDir.equals("asc") && !sortDir.equals("desc")) {
            throw new HttpBadRequest("Invalid sort direction (asc|desc)");
        }
        Sort sortSpec = sortDir.equals("desc")
                ? Sort.by("createdAt").descending()
                : Sort.by("createdAt").ascending();

        Pageable pageable = PageRequest.of(page, size, sortSpec);


        if (!isAdmin()) {
            status = BusCompanyStatus.ENABLED;
        }

        String kw = (keyword == null || keyword.isBlank()) ? null : keyword.trim();

        Page<BusCompany> companyPage = busCompanyRepo.searchByStation(stationId, kw, status, pageable);

        List<CompanyStationItemDTO> items = companyPage.getContent().stream().map(c ->
                CompanyStationItemDTO.builder()
                        .companyId(c.getId())
                        .companyName(c.getCompanyName())
                        .image(c.getImage())
                        .descriptions(c.getDescriptions())
                        .status(c.getStatus())
                        .companyCreatedAt(c.getCreatedAt())
                        .stationId(st.getId())
                        .stationName(st.getName())
                        .build()
        ).toList();

        PaginationDTO pagination = PaginationDTO.builder()
                .currentPage(page)
                .pageSize(size)
                .totalPages(companyPage.getTotalPages() == 0 ? 1 : companyPage.getTotalPages())
                .totalItems(companyPage.getTotalElements())
                .build();

        PaginationResponse<CompanyStationItemDTO> result =
                PaginationResponse.<CompanyStationItemDTO>builder()
                        .items(items)
                        .pagination(pagination)
                        .build();

        return ApiResponse.success(result, "Company list by station");
    }

    @Override
    @Transactional
    public ApiResponse<CompanyStationMutationDTO> register(RegisterCompanyStationRequest req) {
        BusCompany company = busCompanyRepo.findById(req.getCompanyId())
                .orElseThrow(() -> new HttpBadRequest("Bus company not found"));
        Station station = stationRepo.findById(req.getStationId())
                .orElseThrow(() -> new HttpBadRequest("Station not found"));

        if (company.getStatus() != BusCompanyStatus.ENABLED) {
            throw new HttpBadRequest("Company is not active");
        }
        if (station.getStatus() != StationStatus.ENABLED) {
            throw new HttpBadRequest("Station is not active");
        }

        if (companyStationRepo.existsByCompany_IdAndStation_Id(company.getId(), station.getId())) {
            throw new HttpBadRequest("Company already registered in this station");
        }

        CompanyStation cs = new CompanyStation();
        cs.setId(new CompanyStationId(company.getId(), station.getId()));
        cs.setCompany(company);
        cs.setStation(station);
        companyStationRepo.save(cs);

        CompanyStationMutationDTO dto = CompanyStationMutationDTO.builder()
                .companyId(company.getId())
                .companyName(company.getCompanyName())
                .stationId(station.getId())
                .stationName(station.getName())
                .action("ATTACH")
                .timestamp(LocalDateTime.now())
                .build();

        return ApiResponse.success(dto, "Registered company in station successfully");
    }

    //helper -------------------------------------------------
    private boolean isAdmin() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null) return false;
        for (GrantedAuthority a : auth.getAuthorities()) {
            String r = a.getAuthority();
            if ("ROLE_ADMIN".equals(r) || "ADMIN".equals(r)) return true;
        }
        return false;
    }
}
