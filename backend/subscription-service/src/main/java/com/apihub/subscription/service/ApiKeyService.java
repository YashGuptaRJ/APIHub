
package com.apihub.subscription.service;

import java.security.SecureRandom;
import java.util.Base64;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.apihub.subscription.entity.ApiKey;
import com.apihub.subscription.entity.Subscription;
import com.apihub.subscription.entity.SubscriptionStatus;
import com.apihub.subscription.repository.ApiKeyRepository;
import com.apihub.subscription.repository.SubscriptionRepository;

@Service
public class ApiKeyService {

	private final ApiKeyRepository apiKeyRepository;
	private final SubscriptionRepository subscriptionRepository;

	private final SecureRandom secureRandom = new SecureRandom();

	public ApiKeyService(ApiKeyRepository apiKeyRepository, SubscriptionRepository subscriptionRepository) {
		this.apiKeyRepository = apiKeyRepository;
		this.subscriptionRepository = subscriptionRepository;
	}

	@Transactional
	public ApiKey generateApiKey(Long subscriptionId, Long userId) {

		Subscription subscription = subscriptionRepository.findByIdAndUserId(subscriptionId, userId)
				.orElseThrow(() -> new RuntimeException("Subscription not found"));

		if (subscription.getStatus() != SubscriptionStatus.ACTIVE) {
			throw new IllegalStateException("API key can only be generated for active subscriptions");
		}

		if (subscription.getEndDate() == null || !subscription.getEndDate().isAfter(java.time.LocalDateTime.now())) {
			throw new IllegalStateException("Subscription has expired");
		}

		ApiKey apiKey = new ApiKey();
		apiKey.setSubscriptionId(subscriptionId);
		apiKey.setKeyValue(generateUniqueKey());
		apiKey.setStatus("ACTIVE");

		return apiKeyRepository.save(apiKey);
	}

	@Transactional(readOnly = true)
	public List<ApiKey> getMyApiKeys(Long subscriptionId, Long userId) {

		subscriptionRepository.findByIdAndUserId(subscriptionId, userId)
				.orElseThrow(() -> new RuntimeException("Subscription not found"));

		return apiKeyRepository.findBySubscriptionId(subscriptionId);
	}

	@Transactional
	public ApiKey deactivateApiKey(Long apiKeyId, Long userId) {

		ApiKey apiKey = apiKeyRepository.findById(apiKeyId)
				.orElseThrow(() -> new RuntimeException("API key not found"));

		subscriptionRepository.findByIdAndUserId(apiKey.getSubscriptionId(), userId)
				.orElseThrow(() -> new RuntimeException("Access denied"));

		apiKey.setStatus("INACTIVE");

		return apiKeyRepository.save(apiKey);
	}

	@Transactional(readOnly = true)
	public ApiKey validateApiKey(String keyValue) {

		ApiKey apiKey = apiKeyRepository.findByKeyValue(keyValue)
				.orElseThrow(() -> new RuntimeException("Invalid API key"));

		if (!"ACTIVE".equals(apiKey.getStatus())) {
			throw new IllegalStateException("API key is inactive");
		}

		Subscription subscription = subscriptionRepository.findById(apiKey.getSubscriptionId())
				.orElseThrow(() -> new RuntimeException("Subscription not found"));

		if (subscription.getStatus() != SubscriptionStatus.ACTIVE || subscription.getEndDate() == null
				|| !subscription.getEndDate().isAfter(java.time.LocalDateTime.now())) {
			throw new IllegalStateException("Subscription is inactive or expired");
		}

		return apiKey;
	}

	private String generateUniqueKey() {

		String key;

		do {
			byte[] bytes = new byte[32];
			secureRandom.nextBytes(bytes);

			key = "apihub_" + Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);

		} while (apiKeyRepository.existsByKeyValue(key));

		return key;
	}
}
