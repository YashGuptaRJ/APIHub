
package com.apihub.subscription.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.apihub.subscription.entity.Plan;
import com.apihub.subscription.repository.PlanRepository;

@Service
public class PlanService {

	private final PlanRepository planRepository;

	public PlanService(PlanRepository planRepository) {
		this.planRepository = planRepository;
	}

	@Transactional
	public Plan createPlan(Plan plan) {
		plan.setId(null);
		return planRepository.save(plan);
	}

	@Transactional(readOnly = true)
	public List<Plan> getPlansByApiId(Long apiId) {
		return planRepository.findByApiIdOrderByPriceAsc(apiId);
	}

	@Transactional(readOnly = true)
	public Plan getPlanById(Long planId) {
		return planRepository.findById(planId)
				.orElseThrow(() -> new RuntimeException("Plan not found with id: " + planId));
	}

	@Transactional
	public Plan updatePlan(Long planId, Plan updatedPlan) {
		Plan existingPlan = getPlanById(planId);

		existingPlan.setPlanName(updatedPlan.getPlanName());
		existingPlan.setRequestLimit(updatedPlan.getRequestLimit());
		existingPlan.setDurationDays(updatedPlan.getDurationDays());
		existingPlan.setPrice(updatedPlan.getPrice());
		existingPlan.setExtraChargePerThousandRequests(updatedPlan.getExtraChargePerThousandRequests());

		return planRepository.save(existingPlan);
	}

	@Transactional
	public void deletePlan(Long planId) {
		Plan existingPlan = getPlanById(planId);
		planRepository.delete(existingPlan);
	}
}
