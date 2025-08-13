package com.ra.base_spring_boot.dto.resp;

import com.ra.base_spring_boot.dto.req.PaginationDto;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import java.util.List;

@Getter
@Setter
@AllArgsConstructor
public class PaginationResponse<T> {
    private List<T> items;
    private PaginationDto pagination;

}