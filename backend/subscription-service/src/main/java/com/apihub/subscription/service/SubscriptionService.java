
package com.apihub.subscription.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.apihub.subscription.entity.Plan;
import com.apihub.subscription.entity.Subscription;
import com.apihub.subscription.entity.SubscriptionStatus;
import com.apihub.subscription.repository.PlanRepository;
import com.apihub.subscription.repository.SubscriptionRepository;

@Service
public class SubscriptionService {

	private final SubscriptionRepository subscriptionRepository;
	private final PlanRepository planRepository;

	public SubscriptionService(SubscriptionRepository subscriptionRepository, PlanRepository planRepository) {
		this.subscriptionRepository = subscriptionRepository;
		this.planRepository = planRepository;
	}

	@Transactional
	public Subscription createSubscription(Long userId, Long planId) {

		if (userId == null || planId == null) {
			throw new IllegalArgumentException("User ID and Plan ID are required");
		}

		Plan plan = planRepository.findById(planId).orElseThrow(() -> new RuntimeException("Plan not found"));

		LocalDateTime now = LocalDateTime.now();

		List<Subscription> userSubscriptions = subscriptionRepository.findByUserId(userId);

		for (Subscription existing : userSubscriptions) {

			Plan existingPlan = planRepository.findById(existing.getPlanId()).orElse(null);

			if (existingPlan == null || !existingPlan.getApiId().equals(plan.getApiId())) {
				continue;
			}

			// Reuse pending subscription for the same API
			if (existing.getStatus() == SubscriptionStatus.PENDING) {
				return existing;
			}

			// Reject an existing active, unexpired subscription
			if (existing.getStatus() == SubscriptionStatus.ACTIVE && existing.getEndDate() != null
					&& existing.getEndDate().isAfter(now)) {

				throw new IllegalStateException("You already have an active subscription for this API");
			}
		}

		Subscription subscription = new Subscription();
		subscription.setUserId(userId);
		subscription.setPlanId(planId);
		subscription.setStatus(SubscriptionStatus.PENDING);

		return subscriptionRepository.save(subscription);
	}

	@Transactional(readOnly = true)
	public List<Subscription> getMySubscriptions(Long userId) {
		return subscriptionRepository.findByUserIdOrderByCreatedAtDesc(userId);
	}

	@Transactional
	public Subscription cancelSubscription(Long subscriptionId, Long userId) {

		Subscription subscription = subscriptionRepository.findByIdAndUserId(subscriptionId, userId)
				.orElseThrow(() -> new RuntimeException("Subscription not found"));

		if (subscription.getStatus() != SubscriptionStatus.ACTIVE) {
			throw new IllegalStateException("Only active subscriptions can be cancelled");
		}

		subscription.setStatus(SubscriptionStatus.CANCELLED);

		return subscriptionRepository.save(subscription);
	}

	
	@Transactional
	public Subscription activateSubscription(Long subscriptionId) {

		Subscription subscription = subscriptionRepository.findById(subscriptionId)
				.orElseThrow(() -> new RuntimeException("Subscription not found"));

		// Retry-safe: already active means success
		if (subscription.getStatus() == SubscriptionStatus.ACTIVE) {
			return subscription;
		}

		if (subscription.getStatus() != SubscriptionStatus.PENDING) {
			throw new IllegalStateException("Only pending subscriptions can be activated");
		}

		Plan plan = planRepository.findById(subscription.getPlanId())
				.orElseThrow(() -> new RuntimeException("Plan not found"));

		LocalDateTime activationTime = LocalDateTime.now();

		subscription.setStatus(SubscriptionStatus.ACTIVE);
		subscription.setStartDate(activationTime);
		subscription.setEndDate(activationTime.plusDays(plan.getDurationDays()));

		return subscriptionRepository.save(subscription);
	}
	
}
