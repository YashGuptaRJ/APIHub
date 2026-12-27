package com.apihub.core.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.apihub.core.entity.Api;



public interface ApiRepository extends JpaRepository<Api,Long> {

	List<Api> findByStatus(String status);
	List<Api> findByNameContainingIgnoreCaseAndStatus(
	        String name, String status
	);
	List<Api> findByCategoryIgnoreCaseAndStatus(
	        String category, String status
	);
	List<Api> findByProviderId(Long providerId);

	Optional<Api> findByIdAndProviderId(Long id, Long providerId);

	Optional<Api> findByIdAndStatus(Long id, String status);
}
