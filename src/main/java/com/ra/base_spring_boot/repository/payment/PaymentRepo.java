package com.ra.base_spring_boot.repository.payment;

import com.ra.base_spring_boot.model.entity.Payment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;

public interface PaymentRepo extends JpaRepository<Payment, Integer> {
}
