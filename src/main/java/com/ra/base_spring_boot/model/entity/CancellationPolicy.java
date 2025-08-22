package com.ra.base_spring_boot.model.entity;

import com.ra.base_spring_boot.model.BaseObject;
import com.ra.base_spring_boot.model.enums.CancellationPolicyStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(
        name = "cancellation_policy",
        uniqueConstraints = @UniqueConstraint(name = "uk_cancelpolicy_route", columnNames = "route_id")
)
@Getter
@Setter
@NoArgsConstructor
public class CancellationPolicy extends BaseObject {

    @Column(unique = true, nullable = false)
    private String name;

    @Lob
    @Column(name = "descriptions")
    private String descriptions;

    @Column(name = "cancellation_time_limit", nullable = false)
    private Integer cancellationTimeLimit;

    @Column(name = "refund_percentage", nullable = false)
    private Integer refundPercentage;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private CancellationPolicyStatus status;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @OneToOne( optional = false)
    @JoinColumn(name = "route_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_cancelpolicy_route"))
    private Route route;
}
