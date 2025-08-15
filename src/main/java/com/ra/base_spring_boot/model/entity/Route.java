package com.ra.base_spring_boot.model.entity;

import com.ra.base_spring_boot.model.base.BaseObject;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(
        name = "route",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_route_departure_arrival",
                columnNames = {"departure_station_id", "arrival_station_id"}
        )
)
@Getter
@Setter
@NoArgsConstructor
public class Route extends BaseObject {

    @ManyToOne(optional = false)
    @JoinColumn(name = "departure_station_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_route_departure_station"))
    private Station departureStation;

    @ManyToOne( optional = false)
    @JoinColumn(name = "arrival_station_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_route_arrival_station"))
    private Station arrivalStation;

    @Column(name = "price", nullable = false)
    private Double price;


    @Column(name = "duration", nullable = false)
    private Integer duration;

    @Column(name = "distance", nullable = false)
    private Integer distance;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @OneToMany(mappedBy = "route", orphanRemoval = false)
    private Set<Schedule> schedules = new HashSet<>();

    @OneToOne(mappedBy = "route", optional = true)
    private CancellationPolicy cancellationPolicy;
}
