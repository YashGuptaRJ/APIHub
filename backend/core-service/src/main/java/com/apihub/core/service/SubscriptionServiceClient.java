
package com.apihub.core.service;
import java.util.List;

import com.apihub.core.dto.RemotePlanRequest;
import com.apihub.core.dto.RemotePlanResponse;
import com.apihub.core.dto.RemoteSubscriptionResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

@Service
public class SubscriptionServiceClient {

	private final RestClient restClient;

	public SubscriptionServiceClient(RestClient.Builder builder,
			@Value("${subscription.service.url:http://localhost:8082}") String subscriptionServiceUrl) {

		this.restClient = builder.baseUrl(subscriptionServiceUrl).build();
	}

	public void activateSubscription(Long subscriptionId) {

		restClient.put().uri("/api/subscriptions/{subscriptionId}/activate", subscriptionId).retrieve()
				.toBodilessEntity();
	}
	
	public RemoteSubscriptionResponse createSubscription(Long userId, Long planId) {

		return restClient.post().uri(uriBuilder -> uriBuilder.path("/api/subscriptions").queryParam("userId", userId)
				.queryParam("planId", planId).build()).retrieve().body(RemoteSubscriptionResponse.class);
	}
	
	
	public RemotePlanResponse createPlan(RemotePlanRequest request) {
		return restClient.post().uri("/api/plans").body(request).retrieve().body(RemotePlanResponse.class);
	}

	public List<RemotePlanResponse> getPlansByApiId(Long apiId) {
		return restClient.get().uri("/api/plans/api/{apiId}", apiId).retrieve()
				.body(new org.springframework.core.ParameterizedTypeReference<List<RemotePlanResponse>>() {
				});
	}

	public RemotePlanResponse getPlanById(Long planId) {
		return restClient.get().uri("/api/plans/{planId}", planId).retrieve().body(RemotePlanResponse.class);
	}

	public RemotePlanResponse updatePlan(Long planId, RemotePlanRequest request) {

		return restClient.put().uri("/api/plans/{planId}", planId).body(request).retrieve()
				.body(RemotePlanResponse.class);
	}

	public void deletePlan(Long planId) {
		restClient.delete().uri("/api/plans/{planId}", planId).retrieve().toBodilessEntity();
	}
	
	
}
