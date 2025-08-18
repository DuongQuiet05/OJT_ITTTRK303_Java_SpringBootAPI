package com.ra.base_spring_boot.repository;

import com.ra.base_spring_boot.model.entity.Seat;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SeatRepository extends JpaRepository<Seat, Integer> {}
