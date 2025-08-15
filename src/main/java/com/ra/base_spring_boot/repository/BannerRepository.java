package com.ra.base_spring_boot.repository;

import com.ra.base_spring_boot.model.entity.Banner;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface BannerRepository extends JpaRepository<Banner, Integer> {
    List<Banner> findByStatusTrue();
}
