package com.buy_right_here.product_service.catalog.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.buy_right_here.product_service.catalog.entity.Category;

public interface CategoryRepository extends JpaRepository<Category, Long> {
    List<Category> findAllByOrderByNameAsc();

    List<Category> findAllByActiveOrderByNameAsc(boolean active);
}
