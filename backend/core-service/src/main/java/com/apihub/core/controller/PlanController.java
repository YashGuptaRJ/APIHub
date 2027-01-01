
package com.apihub.core.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import com.apihub.core.dto.RemotePlanRequest;
import com.apihub.core.dto.RemotePlanResponse;
import com.apihub.core.service.PlanService;

@RestController
@RequestMapping("/api/apis/{apiId}/plans")
public class PlanController {

	private final PlanService planService;

	public PlanController(PlanService planService) {
		this.planService = planService;
	}

	@PostMapping
	@PreAuthorize("hasRole('API_PROVIDER')")
	public ResponseEntity<RemotePlanResponse> createPlan(@PathVariable Long apiId,
			@RequestBody RemotePlanRequest plan) {

		Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

		String providerEmail = authentication.getName();

		RemotePlanResponse savedPlan = planService.createPlan(apiId, plan, providerEmail);

		return ResponseEntity.ok(savedPlan);
	}

	@GetMapping
	public ResponseEntity<List<RemotePlanResponse>> getPlans(@PathVariable Long apiId) {

		List<RemotePlanResponse> plans = planService.getPlansByApiId(apiId);

		return ResponseEntity.ok(plans);
	}

	@GetMapping("/{planId}")
	public ResponseEntity<RemotePlanResponse> getPlanById(@PathVariable Long apiId, @PathVariable Long planId) {

		RemotePlanResponse plan = planService.getPlanById(apiId, planId);

		return ResponseEntity.ok(plan);
	}

	@PutMapping("/{planId}")
	@PreAuthorize("hasRole('API_PROVIDER')")
	public ResponseEntity<RemotePlanResponse> updatePlan(@PathVariable Long apiId, @PathVariable Long planId,
			@RequestBody RemotePlanRequest updatedPlan) {

		Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

		String providerEmail = authentication.getName();

		RemotePlanResponse plan = planService.updatePlan(apiId, planId, updatedPlan, providerEmail);

		return ResponseEntity.ok(plan);
	}

	@DeleteMapping("/{planId}")
	@PreAuthorize("hasRole('API_PROVIDER')")
	public ResponseEntity<String> deletePlan(@PathVariable Long apiId, @PathVariable Long planId) {

		Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

		String providerEmail = authentication.getName();

		planService.deletePlan(apiId, planId, providerEmail);

		return ResponseEntity.ok("Plan deleted successfully");
	}
}
