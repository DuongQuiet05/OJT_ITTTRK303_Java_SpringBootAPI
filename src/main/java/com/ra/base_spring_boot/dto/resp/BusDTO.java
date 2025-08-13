package com.ra.base_spring_boot.dto.resp;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BusDTO {
    private Long id;
    private String name;
    private String descriptions;
    private String licensePlate;
    private Integer capacity;
    private Long companyId;
    private String status;
}
