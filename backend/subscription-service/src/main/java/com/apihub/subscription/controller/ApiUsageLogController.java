
package com.apihub.subscription.controller;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.apihub.subscription.entity.ApiUsageLog;
import com.apihub.subscription.service.ApiUsageLogService;

@RestController
@RequestMapping("/api/usage")
public class ApiUsageLogController {

	private final ApiUsageLogService usageLogService;

	public ApiUsageLogController(ApiUsageLogService usageLogService) {
		this.usageLogService = usageLogService;
	}

	@PostMapping("/log")
	public ResponseEntity<ApiUsageLog> logUsage(@RequestHeader("X-API-Key") String keyValue,
			@RequestParam String endpoint, @RequestParam String status) {

		return ResponseEntity.ok(usageLogService.logApiUsage(keyValue, endpoint, status));
	}

	@GetMapping("/history/{apiKeyId}")
	public ResponseEntity<List<ApiUsageLog>> getUsageHistory(@PathVariable Long apiKeyId) {

		return ResponseEntity.ok(usageLogService.getUsageHistory(apiKeyId));
	}

	@GetMapping("/analytics/{apiKeyId}")
	public ResponseEntity<Map<String, Object>> getAnalytics(@PathVariable Long apiKeyId) {

		return ResponseEntity.ok(usageLogService.getUsageAnalytics(apiKeyId));
	}

	@GetMapping("/analytics/{apiKeyId}/date-range")
	public ResponseEntity<Map<String, Object>> getAnalyticsByDate(@PathVariable Long apiKeyId,
			@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime start,
			@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime end) {

		return ResponseEntity.ok(usageLogService.getUsageAnalyticsByDate(apiKeyId, start, end));
	}
}

