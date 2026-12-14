package com.buy_right_here.product_service.catalog.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.buy_right_here.product_service.catalog.entity.Brand;

public interface BrandRepository extends JpaRepository<Brand, Long> {
    List<Brand> findAllByOrderByNameAsc();

    List<Brand> findAllByActiveOrderByNameAsc(boolean active);
}
