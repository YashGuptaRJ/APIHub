
package com.apihub.core.service;

import java.nio.charset.StandardCharsets;
import java.net.URI;
import java.net.InetAddress;
import java.time.LocalDateTime;

import org.springframework.http.ResponseEntity;
import org.springframework.util.StreamUtils;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import com.apihub.core.repository.ApiRepository;
import com.apihub.core.entity.Api;
import com.apihub.core.entity.ApiKey;
import com.apihub.core.entity.Subscription;
import com.apihub.core.exception.ApiNotFoundException;
import com.apihub.core.exception.UnauthorizedException;
import com.apihub.core.repository.ApiKeyRepository;

@Service
public class GatewayService {

	private final RestClient restClient;
	private final ApiRepository apiRepository;
	private final ApiKeyRepository apiKeyRepository;
	private final ApiUsageLogService apiUsageLogService;

	public GatewayService(RestClient.Builder restClientBuilder, ApiRepository apiRepository,
			ApiKeyRepository apiKeyRepository, ApiUsageLogService apiUsageLogService) {

		this.restClient = restClientBuilder.build();
		this.apiRepository = apiRepository;
		this.apiKeyRepository = apiKeyRepository;
		this.apiUsageLogService = apiUsageLogService;
	}

	private ApiKey validateApiKey(String keyValue) {

		if (keyValue == null || keyValue.isBlank()) {
			throw new UnauthorizedException("API Key is required");
		}

		return apiKeyRepository.findByKeyValueWithSubscriptionPlanAndApi(keyValue)
				.orElseThrow(() -> new UnauthorizedException("Invalid API Key"));
	}

	private void validateSubscription(ApiKey apiKey) {

		if (!"ACTIVE".equals(apiKey.getStatus())) {
			throw new AccessDeniedException("API Key is inactive");
		}

		Subscription subscription = apiKey.getSubscription();

		if (!"ACTIVE".equals(subscription.getStatus())) {
			throw new AccessDeniedException("Subscription is not active");
		}

		if (subscription.getEndDate() == null || !subscription.getEndDate().isAfter(LocalDateTime.now())) {
			throw new AccessDeniedException("Subscription has expired");
		}
	}

	private Api validateRequestedApi(Long apiId, ApiKey apiKey) {

		Api api = apiRepository.findByIdAndStatus(apiId, "APPROVED")
				.orElseThrow(() -> new ApiNotFoundException("API not found or not approved"));

		Long subscribedApiId = apiKey.getSubscription().getPlan().getApi().getId();

		if (!api.getId().equals(subscribedApiId)) {
			throw new AccessDeniedException("API Key does not have access to this API");
		}

		return api;
	}

	private URI validateProviderUrl(String baseUrl) {

		URI uri;

		try {
			uri = URI.create(baseUrl);
		} catch (IllegalArgumentException ex) {
			throw new IllegalArgumentException("Invalid provider URL");
		}

		String scheme = uri.getScheme();

		if (scheme == null || (!scheme.equalsIgnoreCase("https") && !scheme.equalsIgnoreCase("http"))) {
			throw new IllegalArgumentException("Only HTTP and HTTPS URLs are allowed");
		}

		if (uri.getHost() == null || uri.getUserInfo() != null) {
			throw new IllegalArgumentException("Invalid provider URL");
		}

		try {
			InetAddress address = InetAddress.getByName(uri.getHost());

			if (address.isAnyLocalAddress() || address.isLoopbackAddress() || address.isSiteLocalAddress()
					|| address.isLinkLocalAddress() || address.isMulticastAddress()) {

				throw new IllegalArgumentException("Private or local provider URLs are not allowed");
			}

		} catch (java.net.UnknownHostException ex) {
			throw new IllegalArgumentException("Provider host could not be resolved");
		}

		return uri;
	}

	private URI buildTargetUri(URI baseUri, String endpoint) {

		if (endpoint == null || endpoint.isBlank()) {
			return baseUri;
		}

		if (endpoint.contains("://") || endpoint.contains("\\") || endpoint.contains("?") || endpoint.contains("#")
				|| endpoint.contains("%")) {
			throw new IllegalArgumentException("Invalid API endpoint");
		}

		String normalizedEndpoint = endpoint.startsWith("/") ? endpoint.substring(1) : endpoint;

		String baseUrl = baseUri.toString().replaceAll("/+$", "");

		URI targetUri = URI.create(baseUrl + "/" + normalizedEndpoint);

		if (!targetUri.getHost().equalsIgnoreCase(baseUri.getHost())) {
			throw new IllegalArgumentException("Invalid target host");
		}

		return targetUri;
	}

	

	public ResponseEntity<String> forwardGetRequest(URI targetUri) {

		return restClient.get().uri(targetUri).exchange((request, response) -> {

			String body = StreamUtils.copyToString(response.getBody(), StandardCharsets.UTF_8);

			return ResponseEntity.status(response.getStatusCode()).body(body);
		});
	}

	public ResponseEntity<String> executeGetRequest(Long apiId, String apiKeyValue, String endpoint) {

		ApiKey apiKey = validateApiKey(apiKeyValue);

		validateSubscription(apiKey);

		Api api = validateRequestedApi(apiId, apiKey);

		URI baseUri = validateProviderUrl(api.getBaseUrl());

		URI targetUri = buildTargetUri(baseUri, endpoint);

		try {

			ResponseEntity<String> response = forwardGetRequest(targetUri);

			String status = response.getStatusCode().is2xxSuccessful() ? "SUCCESS" : "FAILED";

			apiUsageLogService.logApiUsage(apiKey, endpoint, status);

			return response;

		} catch (Exception ex) {

			apiUsageLogService.logApiUsage(apiKey, endpoint, "FAILED");

			throw ex;
		}
	}
}
