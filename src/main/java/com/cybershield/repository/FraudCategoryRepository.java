package com.cybershield.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.cybershield.entity.FraudCategory;

public interface FraudCategoryRepository
        extends JpaRepository<FraudCategory, Long> {

    List<FraudCategory> findByActiveTrue();

    boolean existsByNameIgnoreCase(String name);
}