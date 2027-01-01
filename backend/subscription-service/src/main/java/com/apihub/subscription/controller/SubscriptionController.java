
package com.apihub.subscription.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.apihub.subscription.entity.Subscription;
import com.apihub.subscription.service.SubscriptionService;

@RestController
@RequestMapping("/api/subscriptions")
public class SubscriptionController {

	private final SubscriptionService subscriptionService;

	public SubscriptionController(SubscriptionService subscriptionService) {
		this.subscriptionService = subscriptionService;
	}

	@PostMapping
	public ResponseEntity<Subscription> createSubscription(@RequestParam Long userId, @RequestParam Long planId) {

		return ResponseEntity.status(HttpStatus.CREATED).body(subscriptionService.createSubscription(userId, planId));
	}

	@GetMapping("/user/{userId}")
	public ResponseEntity<List<Subscription>> getMySubscriptions(@PathVariable Long userId) {

		return ResponseEntity.ok(subscriptionService.getMySubscriptions(userId));
	}

	@PutMapping("/{subscriptionId}/cancel")
	public ResponseEntity<Subscription> cancelSubscription(@PathVariable Long subscriptionId,
			@RequestParam Long userId) {

		return ResponseEntity.ok(subscriptionService.cancelSubscription(subscriptionId, userId));
	}

	@PutMapping("/{subscriptionId}/activate")
	public ResponseEntity<Subscription> activateSubscription(@PathVariable Long subscriptionId) {

		return ResponseEntity.ok(subscriptionService.activateSubscription(subscriptionId));
	}
}
