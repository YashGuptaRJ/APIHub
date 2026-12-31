
package com.apihub.core.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;

import com.apihub.core.dto.SubscriptionResponse;
import com.apihub.core.entity.Plan;
import com.apihub.core.entity.Subscription;
import com.apihub.core.entity.User;
import com.apihub.core.repository.PlanRepository;
import com.apihub.core.repository.SubscriptionRepository;
import com.apihub.core.repository.UserRepository;

@Service
public class SubscriptionService {

	private final SubscriptionRepository subscriptionRepository;
	private final UserRepository userRepository;
	private final PlanRepository planRepository;

	public SubscriptionService(SubscriptionRepository subscriptionRepository, UserRepository userRepository,
			PlanRepository planRepository) {

		this.subscriptionRepository = subscriptionRepository;
		this.userRepository = userRepository;
		this.planRepository = planRepository;
	}

	// Create Subscription
	public Subscription createSubscription(Long planId, String userEmail) {

		User user = userRepository.findByEmail(userEmail).orElseThrow(() -> new RuntimeException("User not found"));

		Plan plan = planRepository.findById(planId).orElseThrow(() -> new RuntimeException("Plan not found"));

		Subscription subscription = new Subscription();

		subscription.setUser(user);
		subscription.setPlan(plan);

		LocalDateTime startDate = LocalDateTime.now();

		subscription.setStartDate(startDate);
		subscription.setEndDate(startDate.plusDays(plan.getDurationDays()));
		subscription.setStatus("PENDING");

		return subscriptionRepository.save(subscription);
	}

	// Get logged-in user's subscriptions with plan and API details
	public List<SubscriptionResponse> getMySubscriptions(String userEmail) {

		User user = userRepository.findByEmail(userEmail).orElseThrow(() -> new RuntimeException("User not found"));

		List<Subscription> subscriptions = subscriptionRepository.findByUserIdWithPlanAndApi(user.getId());

		return subscriptions.stream().map(this::mapToSubscriptionResponse).toList();
	}

	// Convert Subscription Entity into DTO
	private SubscriptionResponse mapToSubscriptionResponse(Subscription subscription) {

		Plan plan = subscription.getPlan();

		SubscriptionResponse response = new SubscriptionResponse();

		response.setSubscriptionId(subscription.getId());

		response.setPlanId(plan.getId());
		response.setPlanName(plan.getPlanName());

		response.setApiId(plan.getApi().getId());
		response.setApiName(plan.getApi().getName());

		response.setPlanPrice(plan.getPrice());
		response.setRequestLimit(plan.getRequestLimit());
		response.setDurationDays(plan.getDurationDays());

		response.setExtraChargePerThousandRequests(plan.getExtraChargePerThousandRequests());

		response.setStartDate(subscription.getStartDate());
		response.setEndDate(subscription.getEndDate());
		response.setStatus(subscription.getStatus());

		return response;
	}

	// Cancel Subscription
	public void cancelSubscription(Long subscriptionId, String userEmail) {

		User user = userRepository.findByEmail(userEmail).orElseThrow(() -> new RuntimeException("User not found"));

		Subscription subscription = subscriptionRepository.findById(subscriptionId)
				.orElseThrow(() -> new RuntimeException("Subscription not found"));

		if (!subscription.getUser().getId().equals(user.getId())) {
			throw new RuntimeException("You are not the owner of this subscription");
		}

		if (!subscription.getStatus().equals("ACTIVE")) {
			throw new RuntimeException("Only ACTIVE subscriptions can be cancelled");
		}

		subscription.setStatus("CANCELLED");

		subscriptionRepository.save(subscription);
	}
}
