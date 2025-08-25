package com.ra.base_spring_boot.repository.policy;

import com.ra.base_spring_boot.model.entity.CancellationPolicy;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CancellationPolicyRepo extends JpaRepository<CancellationPolicy,Integer> {
    boolean existsByName(String name);
}
