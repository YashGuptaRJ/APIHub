package com.apihub.core.repository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.apihub.core.entity.ApiUsageLog;

public interface ApiUsageLogRepository extends JpaRepository<ApiUsageLog,Long> {


	List<ApiUsageLog> findByApiKeyId(Long apiKeyId);

	long countByApiKeyId(Long apiKeyId);

	long countByApiKeyIdAndStatus(Long apiKeyId, String status);

	//Given Subscription ID ke under jitne bhi API Keys hain, un sabke total usage logs count karna
	long countByApiKeySubscriptionId(Long subscriptionId);

	@Query("SELECT COUNT(l) FROM ApiUsageLog l " +
		       "WHERE l.apiKey.subscription.id = :subscriptionId " +
		       "AND l.status = :status")
		long countBySubscriptionIdAndStatus(
		        @Param("subscriptionId") Long subscriptionId,
		        @Param("status") String status
		);

	@Query("SELECT COUNT(l) FROM ApiUsageLog l " +
		       "WHERE l.apiKey.subscription.id = :subscriptionId " +
		       "AND l.status = :status " +
		       "AND l.requestTime >= :periodStart " +
		       "AND l.requestTime < :periodEnd")
		long countBySubscriptionAndStatusAndPeriod(
		        @Param("subscriptionId") Long subscriptionId,
		        @Param("status") String status,
		        @Param("periodStart") LocalDateTime periodStart,
		        @Param("periodEnd") LocalDateTime periodEnd
		);
}
