package com.example.springsecurity.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.example.springsecurity.model.OrderDetail;

public interface OrderDetailRepository extends JpaRepository<OrderDetail, Long> {
}
