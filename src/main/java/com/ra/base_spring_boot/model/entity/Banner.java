package com.ra.base_spring_boot.model.entity;

import com.ra.base_spring_boot.model.base.BaseObject;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Lob;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "banner")
@Getter
@Setter
@NoArgsConstructor
public class Banner extends BaseObject {
    @Lob
    @Column(name = "banner_url", nullable = false)
    private String bannerUrl;

    @Column(name = "position", nullable = false)
    private String position;

    @Column(name = "status", nullable = false)
    private Boolean status = true;
}
