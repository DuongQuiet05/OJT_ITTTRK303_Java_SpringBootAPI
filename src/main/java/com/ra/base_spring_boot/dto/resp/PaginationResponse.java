package com.ra.base_spring_boot.dto.resp;

import lombok.Getter;
import lombok.Setter;
import java.util.List;

@Getter
@Setter
public class PaginationResponse<T> {
    private List<T> items;
    private Pagination pagination;

    @Getter
    @Setter
    public static class Pagination {
        private int currentPage;
        private int pageSize;
        private int totalPages;
        private long totalItems;
    }
}

