package com.apihub.core.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.apihub.core.entity.ApiUsageLog;

public interface ApiUsageLogRepository extends JpaRepository<ApiUsageLog,Long> {


	List<ApiUsageLog> findByApiKeyId(Long apiKeyId);

	long countByApiKeyId(Long apiKeyId);

	long countByApiKeyIdAndStatus(Long apiKeyId, String status);

	//Given Subscription ID ke under jitne bhi API Keys hain, un sabke total usage logs count karna
	long countByApiKeySubscriptionId(Long subscriptionId);
}
