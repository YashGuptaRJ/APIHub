
package com.apihub.subscription.repository;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.apihub.subscription.entity.ApiUsageLog;

public interface ApiUsageLogRepository extends JpaRepository<ApiUsageLog, Long> {

	List<ApiUsageLog> findByApiKeyIdOrderByRequestTimeDesc(Long apiKeyId);

	List<ApiUsageLog> findByApiKeyIdAndRequestTimeBetween(Long apiKeyId, LocalDateTime start, LocalDateTime end);

	long countByApiKeyId(Long apiKeyId);

	long countByApiKeyIdAndStatus(Long apiKeyId, String status);

	long countByApiKeyIdAndRequestTimeBetween(Long apiKeyId, LocalDateTime start, LocalDateTime end);

	long countByApiKeyIdAndStatusAndRequestTimeBetween(Long apiKeyId, String status, LocalDateTime start,
			LocalDateTime end);
}
