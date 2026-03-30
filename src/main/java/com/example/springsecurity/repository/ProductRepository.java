package com.example.springsecurity.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import com.example.springsecurity.model.Product;

public interface ProductRepository extends JpaRepository<Product, Long> {

    // Tìm kiếm theo tên
    Page<Product> findByNameContainingIgnoreCase(String keyword, Pageable pageable);

    // Lọc theo category
    Page<Product> findByCategoryId(Long categoryId, Pageable pageable);

    // Kết hợp tìm kiếm + lọc
    Page<Product> findByNameContainingIgnoreCaseAndCategoryId(String keyword, Long categoryId, Pageable pageable);

    // Tất cả (phân trang)
    Page<Product> findAll(Pageable pageable);
}
