package com.ra.base_spring_boot.model.entity;

import com.ra.base_spring_boot.model.base.BaseObject;
import com.ra.base_spring_boot.model.constants.BusCompanyStatus;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(
        name = "bus_company"
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BusCompany extends BaseObject {

    @Column(name = "company_name", nullable = false, length = 200, unique = true)
    private String companyName;

    @Lob
    @Column(name = "image")
    private String image;

    @Lob
    @Column(name = "descriptions")
    private String descriptions;

    @Column(name = "status")
    private BusCompanyStatus status = BusCompanyStatus.ENABLE;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @OneToMany(mappedBy = "company")
    private Set<Bus> buses = new HashSet<>();
}
