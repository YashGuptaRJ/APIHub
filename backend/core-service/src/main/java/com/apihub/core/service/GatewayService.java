package com.apihub.core.service;

import java.net.InetAddress;
import java.net.URI;
import java.net.UnknownHostException;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.util.StreamUtils;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.util.UriComponentsBuilder;

import com.apihub.core.entity.Api;
import com.apihub.core.entity.ApiKey;
import com.apihub.core.entity.Subscription;
import com.apihub.core.exception.ApiNotFoundException;
import com.apihub.core.exception.BadGatewayException;
import com.apihub.core.exception.UnauthorizedException;
import com.apihub.core.repository.ApiKeyRepository;
import com.apihub.core.repository.ApiRepository;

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

	// Provider URL validation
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

		if (uri.getHost() == null || uri.getUserInfo() != null || uri.getQuery() != null || uri.getFragment() != null) {

			throw new IllegalArgumentException("Invalid provider URL");
		}

		try {

			InetAddress[] addresses = InetAddress.getAllByName(uri.getHost());

			if (addresses.length == 0) {
				throw new IllegalArgumentException("Provider host could not be resolved");
			}

			// Reject the host if ANY resolved address is unsafe.
			for (InetAddress address : addresses) {

				if (!isPublicAddress(address)) {
					throw new IllegalArgumentException("Private or local provider URLs are not allowed");
				}
			}

		} catch (UnknownHostException ex) {

			throw new IllegalArgumentException("Provider host could not be resolved");
		}

		return uri;
	}

	// Block private, loopback and reserved IP ranges
	private boolean isPublicAddress(InetAddress address) {

		if (address.isAnyLocalAddress() || address.isLoopbackAddress() || address.isLinkLocalAddress()
				|| address.isSiteLocalAddress() || address.isMulticastAddress()) {

			return false;
		}

		byte[] bytes = address.getAddress();

		if (bytes.length == 16) {

			// Block IPv6 Unique Local Addresses (fc00::/7)
			if ((bytes[0] & 0xFE) == 0xFC) {
				return false;
			}

			return true;
		}

		// Additional IPv4 reserved ranges
		int a = bytes[0] & 0xFF;
		int b = bytes[1] & 0xFF;
		int c = bytes[2] & 0xFF;

		if (a == 0 || a == 10 || a == 127 || a >= 224) {
			return false;
		}

		if (a == 100 && b >= 64 && b <= 127) {
			return false;
		}

		if (a == 169 && b == 254) {
			return false;
		}

		if (a == 172 && b >= 16 && b <= 31) {
			return false;
		}

		if (a == 192 && b == 168) {
			return false;
		}

		if (a == 192 && b == 0 && c == 0) {
			return false;
		}

		if (a == 192 && b == 0 && c == 2) {
			return false;
		}

		if (a == 198 && (b == 18 || b == 19)) {
			return false;
		}

		if (a == 198 && b == 51 && c == 100) {
			return false;
		}

		if (a == 203 && b == 0 && c == 113) {
			return false;
		}

		return true;
	}

	// Build and validate provider endpoint
	private URI buildTargetUri(URI baseUri, String endpoint) {

		if (endpoint == null || endpoint.isBlank()) {
			return baseUri;
		}

		if (endpoint.contains("://") || endpoint.contains("\\") || endpoint.contains("?") || endpoint.contains("#")
				|| endpoint.contains("%")) {

			throw new IllegalArgumentException("Invalid API endpoint");
		}

		String normalizedEndpoint = endpoint.startsWith("/") ? endpoint.substring(1) : endpoint;

		String[] segments = normalizedEndpoint.split("/");

		for (String segment : segments) {

			if (segment.equals(".") || segment.equals("..") || segment.isBlank()) {

				throw new IllegalArgumentException("Invalid API endpoint path");
			}
		}

		String baseUrl = baseUri.toString().replaceAll("/+$", "");

		URI targetUri = URI.create(baseUrl + "/" + normalizedEndpoint);

		if (targetUri.getHost() == null || !targetUri.getHost().equalsIgnoreCase(baseUri.getHost())) {

			throw new IllegalArgumentException("Invalid target host");
		}

		return targetUri;
	}

	// Forward GET request to provider
	public ResponseEntity<String> forwardGetRequest(URI targetUri) {

		return restClient.get().uri(targetUri).exchange((request, response) -> {

			String body = StreamUtils.copyToString(response.getBody(), StandardCharsets.UTF_8);

			return ResponseEntity.status(response.getStatusCode()).body(body);
		});
	}

	// Backward-compatible method
	public ResponseEntity<String> executeGetRequest(Long apiId, String apiKeyValue, String endpoint) {

		return executeGetRequest(apiId, apiKeyValue, endpoint, Map.of());
	}

	// Main Gateway execution method
	public ResponseEntity<String> executeGetRequest(Long apiId, String apiKeyValue, String endpoint,
			Map<String, String> queryParams) {

		ApiKey apiKey = validateApiKey(apiKeyValue);

		validateSubscription(apiKey);

		Api api = validateRequestedApi(apiId, apiKey);

		URI baseUri = validateProviderUrl(api.getBaseUrl());

		URI targetUri = buildTargetUri(baseUri, endpoint);

		// Forward query parameters
		if (queryParams != null && !queryParams.isEmpty()) {

			UriComponentsBuilder uriBuilder = UriComponentsBuilder.fromUri(targetUri);

			queryParams.forEach((key, value) -> {

				if (key == null || key.isBlank()) {
					throw new IllegalArgumentException("Invalid query parameter name");
				}

				uriBuilder.queryParam(key, value);
			});

			targetUri = uriBuilder.build().encode().toUri();
		}

		ResponseEntity<String> response;

		// Provider request and error handling
		try {
		    response = forwardGetRequest(targetUri);

		} catch (ResourceAccessException ex) {

		    apiUsageLogService.logApiUsage(apiKey, endpoint, "FAILED");

		    throw new BadGatewayException("Provider connection failed or timed out");
		}

		// Exactly one usage-log attempt per completed request
		String status = response.getStatusCode().is2xxSuccessful() ? "SUCCESS" : "FAILED";

		apiUsageLogService.logApiUsage(apiKey, endpoint, status);

		return response;
	}
}
