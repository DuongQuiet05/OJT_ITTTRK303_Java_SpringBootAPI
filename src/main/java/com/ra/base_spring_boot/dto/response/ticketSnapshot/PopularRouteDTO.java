package com.ra.base_spring_boot.dto.response.ticketSnapshot;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PopularRouteDTO {
    private Long routeId;
    private Long ticketCount;
}
