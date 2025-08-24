package com.ra.base_spring_boot.repository.banner;

import com.ra.base_spring_boot.model.entity.Banner;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BannerRepo extends JpaRepository<Banner,Integer> {

    boolean existsByPosition(String position);

    boolean existsByPositionAndIdNot(String newPos, Integer id);
}
