package com.ra.base_spring_boot.repository.busReviewRepo;

import com.ra.base_spring_boot.model.entity.BusReview;
import com.ra.base_spring_boot.model.enums.BusReviewStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.Optional;

public interface BusReviewRepo extends JpaRepository<BusReview, Integer>, JpaSpecificationExecutor<BusReview> {
    Page<BusReview> findByBus_Id(Integer busId, Pageable pageable);
    Page<BusReview> findByBusIdAndReviewContainingIgnoreCase(Integer busId, String keyword, Pageable pageable);
    Page<BusReview> findByBus_IdAndStatus(Integer busId, BusReviewStatus status, Pageable pageable);
    Page<BusReview> findByBus_IdAndStatusAndReviewContainingIgnoreCase(Integer busId, BusReviewStatus status, String keyword, Pageable pageable);


    Optional<BusReview> findByBus_IdAndAccount_Id(Integer busId, Integer accountId);

}
