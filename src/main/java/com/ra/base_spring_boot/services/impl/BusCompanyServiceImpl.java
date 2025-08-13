package com.ra.base_spring_boot.services.impl;

import com.ra.base_spring_boot.dto.req.BusCompanyRequest;
import com.ra.base_spring_boot.dto.resp.BusCompanyResponse;
import com.ra.base_spring_boot.dto.resp.PaginationResponse;
import com.ra.base_spring_boot.model.constants.BusCompanyStatus;
import com.ra.base_spring_boot.model.entity.BusCompany;
import com.ra.base_spring_boot.repository.BusCompanyRepository;
import com.ra.base_spring_boot.services.BusCompanyService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class BusCompanyServiceImpl implements BusCompanyService {

    private final BusCompanyRepository repository;

    private BusCompanyResponse mapToResp(BusCompany entity) {
        return BusCompanyResponse.builder()
                .id(entity.getId())
                .companyName(entity.getCompanyName())
                .image(entity.getImage())
                .descriptions(entity.getDescriptions())
                .status(entity.getStatus())
                .build();
    }

    @Override
    public PaginationResponse<BusCompanyResponse> getAll(String search, Pageable pageable) {
        Page<BusCompanyResponse> pageResult;

        if (search != null && !search.trim().isEmpty()) {
            pageResult = repository.findByStatusAndCompanyNameContainingIgnoreCase(
                    BusCompanyStatus.ENABLE, search, pageable
            ).map(this::mapToResp);
        } else {
            pageResult = repository.findByStatus(BusCompanyStatus.ENABLE, pageable)
                    .map(this::mapToResp);
        }

        PaginationResponse<BusCompanyResponse> response = new PaginationResponse<>();
        response.setItems(pageResult.getContent());

        PaginationResponse.Pagination pagination = new PaginationResponse.Pagination();
        pagination.setCurrentPage(pageResult.getNumber());
        pagination.setPageSize(pageResult.getSize());
        pagination.setTotalPages(pageResult.getTotalPages());
        pagination.setTotalItems(pageResult.getTotalElements());

        response.setPagination(pagination);
        return response;
    }

    @Override
    public Optional<BusCompanyResponse> getById(Integer id) {
        return repository.findById(id).map(this::mapToResp);
    }

    @Override
    public BusCompanyResponse create(BusCompanyRequest req) {
        BusCompany busCompany = BusCompany.builder()
                .companyName(req.getCompanyName())
                .image(req.getImage())
                .descriptions(req.getDescriptions())
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .status(BusCompanyStatus.ENABLE)
                .build();
        return mapToResp(repository.save(busCompany));
    }

    @Override
    public Optional<BusCompanyResponse> update(Integer id, BusCompanyRequest req) {
        return repository.findById(id).map(existing -> {
            existing.setCompanyName(req.getCompanyName());
            existing.setImage(req.getImage());
            existing.setDescriptions(req.getDescriptions());
            existing.setUpdatedAt(LocalDateTime.now());
            return mapToResp(repository.save(existing));
        });
    }

    @Override
    public boolean delete(Integer id) {
        return repository.findById(id).map(busCompany -> {
            busCompany.setStatus(BusCompanyStatus.DISABLE);
            repository.save(busCompany);
            return true;
        }).orElse(false);
    }
}
