

package com.apihub.core.service;
import com.apihub.core.dto.RemoteSubscriptionResponse;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.apihub.core.dto.SubscriptionResponse;
import com.apihub.core.entity.Api;
import com.apihub.core.entity.Plan;
import com.apihub.core.entity.Subscription;
import com.apihub.core.entity.User;
import com.apihub.core.exception.BadRequestException;
import com.apihub.core.exception.ConflictException;
import com.apihub.core.repository.PlanRepository;
import com.apihub.core.repository.SubscriptionRepository;
import com.apihub.core.repository.UserRepository;

@Service
public class SubscriptionService {

    private final SubscriptionRepository subscriptionRepository;
    private final UserRepository userRepository;
    private final PlanRepository planRepository;
    private final SubscriptionServiceClient subscriptionServiceClient;

    public SubscriptionService(
            SubscriptionRepository subscriptionRepository,
            UserRepository userRepository,
            PlanRepository planRepository,
            SubscriptionServiceClient subscriptionServiceClient) {

        this.subscriptionRepository = subscriptionRepository;
        this.userRepository = userRepository;
        this.planRepository = planRepository;
        this.subscriptionServiceClient = subscriptionServiceClient;
    }

    // Create or reuse subscription.
	@Transactional
	public RemoteSubscriptionResponse createSubscription(Long planId, String userEmail) {

		// Validate user
		User user = userRepository.findByEmailForUpdate(userEmail)
				.orElseThrow(() -> new RuntimeException("User not found"));

		if (!Boolean.TRUE.equals(user.getEnabled())) {
			throw new AccessDeniedException("User account is disabled");
		}

		if (!"USER".equalsIgnoreCase(user.getRole())) {
			throw new AccessDeniedException("Only users can purchase API subscriptions");
		}

		// Validate plan and API
		Plan plan = planRepository.findById(planId).orElseThrow(() -> new RuntimeException("Plan not found"));

		Api api = plan.getApi();

		if (!"APPROVED".equalsIgnoreCase(api.getStatus())) {
			throw new BadRequestException("Subscription is not available for this API");
		}

		// Create subscription in Subscription Microservice
		return subscriptionServiceClient.createSubscription(user.getId(), planId);
	}

    // Get logged-in user's subscriptions.
    @Transactional(readOnly = true)
    public List<SubscriptionResponse> getMySubscriptions(String userEmail) {

        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));

        List<Subscription> subscriptions =
                subscriptionRepository.findByUserIdWithPlanAndApi(user.getId());

        return subscriptions.stream()
                .map(this::mapToSubscriptionResponse)
                .toList();
    }

    // Convert Subscription Entity into DTO.
    private SubscriptionResponse mapToSubscriptionResponse(
            Subscription subscription) {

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

        response.setExtraChargePerThousandRequests(
                plan.getExtraChargePerThousandRequests());

        response.setStartDate(subscription.getStartDate());
        response.setEndDate(subscription.getEndDate());
        response.setStatus(subscription.getStatus());

        return response;
    }

    // Cancel subscription.
    @Transactional
    public void cancelSubscription(Long subscriptionId, String userEmail) {

        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Subscription subscription = subscriptionRepository.findById(subscriptionId)
                .orElseThrow(() -> new RuntimeException("Subscription not found"));

        if (!subscription.getUser().getId().equals(user.getId())) {
            throw new RuntimeException(
                    "You are not the owner of this subscription");
        }

        if (!"ACTIVE".equalsIgnoreCase(subscription.getStatus())) {
            throw new RuntimeException(
                    "Only ACTIVE subscriptions can be cancelled");
        }

        subscription.setStatus("CANCELLED");

        subscriptionRepository.save(subscription);
    }
}
