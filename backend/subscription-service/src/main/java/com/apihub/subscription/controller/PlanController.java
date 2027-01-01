
package com.apihub.subscription.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.apihub.subscription.entity.Plan;
import com.apihub.subscription.service.PlanService;

@RestController
@RequestMapping("/api/plans")
public class PlanController {

	private final PlanService planService;

	public PlanController(PlanService planService) {
		this.planService = planService;
	}

	@PostMapping
	public ResponseEntity<Plan> createPlan(@RequestBody Plan plan) {
		return ResponseEntity.status(HttpStatus.CREATED).body(planService.createPlan(plan));
	}

	@GetMapping("/api/{apiId}")
	public ResponseEntity<List<Plan>> getPlansByApiId(@PathVariable Long apiId) {
		return ResponseEntity.ok(planService.getPlansByApiId(apiId));
	}

	@GetMapping("/{planId}")
	public ResponseEntity<Plan> getPlanById(@PathVariable Long planId) {
		return ResponseEntity.ok(planService.getPlanById(planId));
	}

	@PutMapping("/{planId}")
	public ResponseEntity<Plan> updatePlan(@PathVariable Long planId, @RequestBody Plan plan) {
		return ResponseEntity.ok(planService.updatePlan(planId, plan));
	}

	@DeleteMapping("/{planId}")
	public ResponseEntity<Void> deletePlan(@PathVariable Long planId) {
		planService.deletePlan(planId);
		return ResponseEntity.noContent().build();
	}
}

