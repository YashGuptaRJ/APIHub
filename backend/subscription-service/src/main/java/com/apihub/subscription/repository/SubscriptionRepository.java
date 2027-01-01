
package com.apihub.subscription.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.apihub.subscription.entity.Subscription;
import com.apihub.subscription.entity.SubscriptionStatus;

public interface SubscriptionRepository extends JpaRepository<Subscription, Long> {

	List<Subscription> findByUserId(Long userId);

	List<Subscription> findByUserIdOrderByCreatedAtDesc(Long userId);

	List<Subscription> findByUserIdAndStatus(Long userId, SubscriptionStatus status);

	Optional<Subscription> findByIdAndUserId(Long id, Long userId);

	boolean existsByUserIdAndPlanIdAndStatus(Long userId, Long planId, SubscriptionStatus status);
}

