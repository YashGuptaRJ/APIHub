package com.apihub.core.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.apihub.core.entity.Plan;

public interface PlanRepository extends JpaRepository <Plan,Long>{

	//All plans of an Api
	List<Plan> findByApiId(Long apiId);
	
	// One specific plan
	Optional<Plan> findById(Long id);
	
	//To find a plan using both plan and apiId
	Optional<Plan> findByIdAndApiId(Long id, Long apiId);
}
