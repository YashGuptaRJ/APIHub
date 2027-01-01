
package com.apihub.subscription.service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.apihub.subscription.entity.ApiKey;
import com.apihub.subscription.entity.ApiUsageLog;
import com.apihub.subscription.repository.ApiUsageLogRepository;

@Service
public class ApiUsageLogService {

	private final ApiUsageLogRepository usageLogRepository;
	private final ApiKeyService apiKeyService;

	public ApiUsageLogService(ApiUsageLogRepository usageLogRepository, ApiKeyService apiKeyService) {
		this.usageLogRepository = usageLogRepository;
		this.apiKeyService = apiKeyService;
	}

	@Transactional
	public ApiUsageLog logApiUsage(String keyValue, String endpoint, String status) {

		ApiKey apiKey = apiKeyService.validateApiKey(keyValue);

		return logApiUsage(apiKey, endpoint, status);
	}

	@Transactional
	public ApiUsageLog logApiUsage(ApiKey apiKey, String endpoint, String status) {

		ApiUsageLog log = new ApiUsageLog();
		log.setApiKeyId(apiKey.getId());
		log.setEndpoint(endpoint);
		log.setStatus(status);
		log.setRequestTime(LocalDateTime.now());

		return usageLogRepository.save(log);
	}

	@Transactional(readOnly = true)
	public List<ApiUsageLog> getUsageHistory(Long apiKeyId) {
		return usageLogRepository.findByApiKeyIdOrderByRequestTimeDesc(apiKeyId);
	}

	@Transactional(readOnly = true)
	public Map<String, Object> getUsageAnalytics(Long apiKeyId) {

		long totalRequests = usageLogRepository.countByApiKeyId(apiKeyId);

		long successfulRequests = usageLogRepository.countByApiKeyIdAndStatus(apiKeyId, "SUCCESS");

		long failedRequests = usageLogRepository.countByApiKeyIdAndStatus(apiKeyId, "FAILED");

		Map<String, Object> analytics = new HashMap<>();
		analytics.put("totalRequests", totalRequests);
		analytics.put("successfulRequests", successfulRequests);
		analytics.put("failedRequests", failedRequests);

		return analytics;
	}

	@Transactional(readOnly = true)
	public Map<String, Object> getUsageAnalyticsByDate(Long apiKeyId, LocalDateTime start, LocalDateTime end) {

		List<ApiUsageLog> logs = usageLogRepository.findByApiKeyIdAndRequestTimeBetween(apiKeyId, start, end);

		long total = logs.size();

		long successful = logs.stream().filter(log -> "SUCCESS".equals(log.getStatus())).count();

		long failed = logs.stream().filter(log -> "FAILED".equals(log.getStatus())).count();

		Map<String, Object> analytics = new HashMap<>();
		analytics.put("totalRequests", total);
		analytics.put("successfulRequests", successful);
		analytics.put("failedRequests", failed);
		analytics.put("startDate", start);
		analytics.put("endDate", end);

		return analytics;
	}

	@Transactional(readOnly = true)
	public long getSuccessfulRequests(Long apiKeyId, LocalDateTime start, LocalDateTime end) {

		return usageLogRepository.countByApiKeyIdAndStatusAndRequestTimeBetween(apiKeyId, "SUCCESS", start, end);
	}
}
