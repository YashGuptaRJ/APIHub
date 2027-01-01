
package com.apihub.subscription.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.apihub.subscription.entity.ApiKey;
import com.apihub.subscription.service.ApiKeyService;

@RestController
@RequestMapping("/api/keys")
public class ApiKeyController {

	private final ApiKeyService apiKeyService;

	public ApiKeyController(ApiKeyService apiKeyService) {
		this.apiKeyService = apiKeyService;
	}

	@PostMapping("/generate/{subscriptionId}")
	public ResponseEntity<ApiKey> generateApiKey(@PathVariable Long subscriptionId, @RequestParam Long userId) {

		return ResponseEntity.status(HttpStatus.CREATED).body(apiKeyService.generateApiKey(subscriptionId, userId));
	}

	@GetMapping("/{subscriptionId}")
	public ResponseEntity<List<ApiKey>> getMyApiKeys(@PathVariable Long subscriptionId, @RequestParam Long userId) {

		return ResponseEntity.ok(apiKeyService.getMyApiKeys(subscriptionId, userId));
	}

	@PutMapping("/{apiKeyId}/deactivate")
	public ResponseEntity<ApiKey> deactivateApiKey(@PathVariable Long apiKeyId, @RequestParam Long userId) {

		return ResponseEntity.ok(apiKeyService.deactivateApiKey(apiKeyId, userId));
	}

	@GetMapping("/validate")
	public ResponseEntity<ApiKey> validateApiKey(@RequestParam String keyValue) {

		return ResponseEntity.ok(apiKeyService.validateApiKey(keyValue));
	}
}
