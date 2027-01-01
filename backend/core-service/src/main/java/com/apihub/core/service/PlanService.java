
package com.apihub.core.service;

import java.util.List;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import com.apihub.core.dto.RemotePlanRequest;
import com.apihub.core.dto.RemotePlanResponse;
import com.apihub.core.entity.Api;
import com.apihub.core.entity.User;
import com.apihub.core.exception.BadRequestException;
import com.apihub.core.repository.ApiRepository;
import com.apihub.core.repository.UserRepository;

@Service
public class PlanService {

	private final ApiRepository apiRepository;
	private final UserRepository userRepository;
	private final SubscriptionServiceClient subscriptionServiceClient;

	public PlanService(ApiRepository apiRepository, UserRepository userRepository,
			SubscriptionServiceClient subscriptionServiceClient) {

		this.apiRepository = apiRepository;
		this.userRepository = userRepository;
		this.subscriptionServiceClient = subscriptionServiceClient;
	}

	public RemotePlanResponse createPlan(Long apiId, RemotePlanRequest request, String providerEmail) {

		User provider = userRepository.findByEmail(providerEmail)
				.orElseThrow(() -> new BadRequestException("Provider not found"));

		Api api = apiRepository.findById(apiId).orElseThrow(() -> new BadRequestException("API not found"));

		if (!api.getProvider().getId().equals(provider.getId())) {
			throw new AccessDeniedException("You are not the owner of this API");
		}

		if (!"APPROVED".equalsIgnoreCase(api.getStatus())) {
			throw new BadRequestException("Plans can only be created for APPROVED APIs");
		}

		RemotePlanRequest remoteRequest = new RemotePlanRequest(request.planName(), request.requestLimit(),
				request.durationDays(), request.price(), request.extraChargePerThousandRequests(), apiId);

		return subscriptionServiceClient.createPlan(remoteRequest);
	}

	public List<RemotePlanResponse> getPlansByApiId(Long apiId) {

		Api api = apiRepository.findById(apiId).orElseThrow(() -> new BadRequestException("API not found"));

		if (!"APPROVED".equalsIgnoreCase(api.getStatus())) {
			throw new BadRequestException("API is not approved");
		}

		return subscriptionServiceClient.getPlansByApiId(apiId);
	}

	public RemotePlanResponse getPlanById(Long apiId, Long planId) {

		RemotePlanResponse plan = subscriptionServiceClient.getPlanById(planId);

		if (plan == null || !plan.apiId().equals(apiId)) {
			throw new BadRequestException("Plan does not belong to this API");
		}

		return plan;
	}

	public RemotePlanResponse updatePlan(Long apiId, Long planId, RemotePlanRequest updatedPlan, String providerEmail) {

		User provider = userRepository.findByEmail(providerEmail)
				.orElseThrow(() -> new BadRequestException("Provider not found"));

		Api api = apiRepository.findById(apiId).orElseThrow(() -> new BadRequestException("API not found"));

		if (!api.getProvider().getId().equals(provider.getId())) {
			throw new AccessDeniedException("You are not the owner of this API");
		}

		getPlanById(apiId, planId);

		RemotePlanRequest request = new RemotePlanRequest(updatedPlan.planName(), updatedPlan.requestLimit(),
				updatedPlan.durationDays(), updatedPlan.price(), updatedPlan.extraChargePerThousandRequests(), apiId);

		return subscriptionServiceClient.updatePlan(planId, request);
	}

	public void deletePlan(Long apiId, Long planId, String providerEmail) {

		User provider = userRepository.findByEmail(providerEmail)
				.orElseThrow(() -> new BadRequestException("Provider not found"));

		Api api = apiRepository.findById(apiId).orElseThrow(() -> new BadRequestException("API not found"));

		if (!api.getProvider().getId().equals(provider.getId())) {
			throw new AccessDeniedException("You are not the owner of this API");
		}

		getPlanById(apiId, planId);

		subscriptionServiceClient.deletePlan(planId);
	}
}
