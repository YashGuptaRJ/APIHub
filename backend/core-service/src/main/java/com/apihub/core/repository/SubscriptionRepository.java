package com.apihub.core.repository;

import java.util.List;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.apihub.core.entity.Subscription;

public interface SubscriptionRepository extends JpaRepository <Subscription,Long> {

	List<Subscription>findByUserId(Long userId);

	List<Subscription>findByStatus(String status);


	//Subscription ID  & User ID dono match hone par hi subscription return hogi
	Optional<Subscription> findByIdAndUserId(Long id, Long userId);



	@Query("""
		    SELECT s FROM Subscription s
		    JOIN FETCH s.plan
		    JOIN FETCH s.user
		    WHERE s.id = :subscriptionId
		""")
		Optional<Subscription> findByIdWithPlan(
		        @Param("subscriptionId") Long subscriptionId
		);

}
