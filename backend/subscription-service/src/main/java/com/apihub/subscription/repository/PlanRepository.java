package com.apihub.subscription.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.apihub.subscription.entity.Plan;

public interface PlanRepository extends JpaRepository<Plan, Long> {

    List<Plan> findByApiId(Long apiId);

    List<Plan> findByApiIdOrderByPriceAsc(Long apiId);

    boolean existsByApiId(Long apiId);
}