package com.apihub.core.controller;

import java.util.List;
import com.apihub.core.dto.UsageBillResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import com.apihub.core.dto.UsageAnalyticsResponse;
import com.apihub.core.entity.ApiKey;
import com.apihub.core.entity.ApiUsageLog;
import com.apihub.core.service.ApiUsageLogService;

@RestController
@RequestMapping("/api/usage")
public class ApiUsageLogController {

	private final ApiUsageLogService usageLogService;

	public ApiUsageLogController(ApiUsageLogService usageLogService) {
		this.usageLogService = usageLogService;
	}

	@PostMapping("/log")
	public ResponseEntity<ApiUsageLog> logApiUsage(@RequestParam String key, @RequestParam String endpoint,
			@RequestParam String status) {

		ApiUsageLog usageLog = usageLogService.logApiUsage(key, endpoint, status);

		return ResponseEntity.ok(usageLog);
	}

	@GetMapping("/{apiKeyId}")
	@PreAuthorize("hasRole('USER')")
	public ResponseEntity<List<ApiUsageLog>> getUsageHistory(@PathVariable Long apiKeyId) {

		Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

		String userEmail = authentication.getName();

		List<ApiUsageLog> logs = usageLogService.getUsageHistory(apiKeyId, userEmail);

		return ResponseEntity.ok(logs);
	}

	@GetMapping("/{apiKeyId}/count")
	@PreAuthorize("hasRole('USER')")
	public ResponseEntity<Long> getTotalRequests(@PathVariable Long apiKeyId) {

		Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

		String userEmail = authentication.getName();

		long count = usageLogService.getTotalRequests(apiKeyId, userEmail);

		return ResponseEntity.ok(count);
	}

	@GetMapping("/{apiKeyId}/success")
	@PreAuthorize("hasRole('USER')")
	public ResponseEntity<Long> getSuccessfulRequests(@PathVariable Long apiKeyId) {

		Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

		String userEmail = authentication.getName();

		long count = usageLogService.getSuccessfulRequests(apiKeyId, userEmail);

		return ResponseEntity.ok(count);
	}

	@GetMapping("/{apiKeyId}/failed")
	@PreAuthorize("hasRole('USER')")
	public ResponseEntity<Long> getFailedRequests(@PathVariable Long apiKeyId) {

		Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

		String userEmail = authentication.getName();

		long count = usageLogService.getFailedRequests(apiKeyId, userEmail);

		return ResponseEntity.ok(count);
	}

	@GetMapping("/{apiKeyId}/analytics")
	@PreAuthorize("hasRole('USER')")
	public ResponseEntity<UsageAnalyticsResponse> getUsageAnalytics(@PathVariable Long apiKeyId) {

		Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

		String userEmail = authentication.getName();

		UsageAnalyticsResponse response = usageLogService.getUsageAnalytics(apiKeyId, userEmail);

		return ResponseEntity.ok(response);
	}

	@GetMapping("/bill/{subscriptionId}")
	@PreAuthorize("hasRole('USER')")
	public ResponseEntity<UsageBillResponse> getUsageBill(@PathVariable Long subscriptionId) {

		Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

		String userEmail = authentication.getName();

		UsageBillResponse response = usageLogService.calculateUsageBill(subscriptionId, userEmail);

		return ResponseEntity.ok(response);
	}

}
