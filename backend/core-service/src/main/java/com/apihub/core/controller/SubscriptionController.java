
package com.apihub.core.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import com.apihub.core.dto.SubscriptionResponse;
import com.apihub.core.dto.RemoteSubscriptionResponse;
import com.apihub.core.service.SubscriptionService;

@RestController
@RequestMapping("/api/subscriptions")
public class SubscriptionController {

	private final SubscriptionService subscriptionService;

	public SubscriptionController(SubscriptionService subscriptionService) {
		this.subscriptionService = subscriptionService;
	}

	// Create Subscription
	@PostMapping("/{planId}")
	@PreAuthorize("hasRole('USER')")
	public ResponseEntity<RemoteSubscriptionResponse> createSubscription(@PathVariable Long planId) {

		Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

		String userEmail = authentication.getName();

		RemoteSubscriptionResponse subscription = subscriptionService.createSubscription(planId, userEmail);

		return ResponseEntity.ok(subscription);
	}

	// Get logged-in user's subscriptions
	@GetMapping
	@PreAuthorize("hasRole('USER')")
	public ResponseEntity<List<SubscriptionResponse>> getMySubscriptions() {

		Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

		String userEmail = authentication.getName();

		List<SubscriptionResponse> subscriptions = subscriptionService.getMySubscriptions(userEmail);

		return ResponseEntity.ok(subscriptions);
	}

	// Cancel Subscription
	@PutMapping("/{subscriptionId}/cancel")
	@PreAuthorize("hasRole('USER')")
	public ResponseEntity<String> cancelSubscription(@PathVariable Long subscriptionId) {

		Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

		String userEmail = authentication.getName();

		subscriptionService.cancelSubscription(subscriptionId, userEmail);

		return ResponseEntity.ok("Subscription cancelled successfully");
	}
}
