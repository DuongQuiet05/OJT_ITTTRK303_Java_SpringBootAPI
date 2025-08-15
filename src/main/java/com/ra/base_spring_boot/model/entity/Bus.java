package com.ra.base_spring_boot.model.entity;

import com.ra.base_spring_boot.model.base.BaseObject;
import com.ra.base_spring_boot.model.constants.BusStatus;
import com.ra.base_spring_boot.model.entity.weeks.BusStation;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "bus")
@Getter
@Setter
@NoArgsConstructor
public class Bus extends BaseObject {

    @Column(name = "name", nullable = false)
    private String name;

    @Lob
    @Column(name = "descriptions")
    private String descriptions;


    @Column(name = "license_plate", nullable = false, length = 50, unique = true)
    private String licensePlate;

    @Column(name = "capacity", nullable = false)
    private Integer capacity;       // dung tích

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @ManyToOne(optional = false)
    @JoinColumn(name = "company_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_bus_company"))
    private BusCompany company;

    @OneToMany(mappedBy = "bus")
    private Set<Seat> seats = new HashSet<>();

    @OneToMany(mappedBy = "bus")
    private Set<BusImage> images = new HashSet<>();

    @OneToMany(mappedBy = "bus")
    private Set<BusReview> reviews = new HashSet<>();

    @OneToMany(mappedBy = "bus")
    private Set<Schedule> schedules = new HashSet<>();

    @OneToMany(mappedBy = "bus")
    private Set<BusStation> busStations = new HashSet<>();
    
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private BusStatus status;

}
