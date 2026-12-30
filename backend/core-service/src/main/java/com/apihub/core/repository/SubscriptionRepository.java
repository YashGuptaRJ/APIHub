
package com.apihub.core.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.apihub.core.entity.Subscription;

public interface SubscriptionRepository extends JpaRepository<Subscription, Long> {

	List<Subscription> findByUserId(Long userId);

	List<Subscription> findByStatus(String status);

	// Subscription ID and User ID dono match hone chahiye
	Optional<Subscription> findByIdAndUserId(Long id, Long userId);

	// Existing method - InvoiceService ke liye
	@Query("""
			SELECT s FROM Subscription s
			JOIN FETCH s.plan
			JOIN FETCH s.user
			WHERE s.id = :subscriptionId
			""")
	Optional<Subscription> findByIdWithPlan(@Param("subscriptionId") Long subscriptionId);

	// Subscription ke saath Plan aur API details bhi fetch hongi
	@Query("""
			SELECT s FROM Subscription s
			JOIN FETCH s.plan p
			JOIN FETCH p.api
			WHERE s.user.id = :userId
			""")
	List<Subscription> findByUserIdWithPlanAndApi(@Param("userId") Long userId);
}
