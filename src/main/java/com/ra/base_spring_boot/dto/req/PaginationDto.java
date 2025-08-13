package com.ra.base_spring_boot.dto.req;

import lombok.AllArgsConstructor;
import lombok.Data;

@AllArgsConstructor
@Data
public class PaginationDto {
    private int currentPage;
    private int pageSize;
    private int totalPages;
    private long totalItems;
}
