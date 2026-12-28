
package com.apihub.core.controller;

import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.apihub.core.service.GatewayService;

import jakarta.servlet.http.HttpServletRequest;

@RestController
@RequestMapping("/gateway")
public class GatewayController {

	private final GatewayService gatewayService;

	public GatewayController(GatewayService gatewayService) {
		this.gatewayService = gatewayService;
	}

	@GetMapping("/{apiId}/**")
	public ResponseEntity<String> executeGetRequest(@PathVariable Long apiId,
			@RequestHeader(value = "X-API-Key", required = false) String apiKey, HttpServletRequest request) {

		String requestUri = request.getRequestURI();

		String endpoint = requestUri.substring(("/gateway/" + apiId).length());

		if (endpoint.startsWith("/")) {
			endpoint = endpoint.substring(1);
		}

		// Extract query parameters
		Map<String, String> queryParams = new java.util.LinkedHashMap<>();

		request.getParameterMap().forEach((key, values) -> {

			if (values != null && values.length > 0) {
				queryParams.put(key, values[0]);
			}
		});

		return gatewayService.executeGetRequest(apiId, apiKey, endpoint, queryParams);
	}
}
