package com.apihub.core.controller;

import org.springframework.security.core.Authentication;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;

import com.apihub.core.dto.RegisterRequest;
import com.apihub.core.dto.LoginRequest;
import com.apihub.core.dto.ProviderRegisterRequest;
import com.apihub.core.dto.UserProfileResponse;

import com.apihub.core.entity.User;
import com.apihub.core.service.UserService;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

	private final UserService userService;

	public AuthController(UserService userService) {
		this.userService = userService;
	}

	@PostMapping("/register")
	public ResponseEntity<String> register(@Valid @RequestBody RegisterRequest request) {

		User user = userService.registerUser(request);

		return ResponseEntity.ok("registration successfull User Id: " + user.getId());
	}

	@PostMapping("/login")
	public ResponseEntity<String> login(@RequestBody LoginRequest request) {

		String token = userService.loginUser(request);

		return ResponseEntity.ok(token);
	}

	@PostMapping("/register/provider")
	public ResponseEntity<String> registerProvider(@Valid @RequestBody ProviderRegisterRequest request) {

		User user = userService.registerProvider(request);

		return ResponseEntity.ok("Provider Registration Successful. User Id: " + user.getId());
	}

	@GetMapping("/me")
	public ResponseEntity<UserProfileResponse> getCurrentUser(Authentication authentication) {

		UserProfileResponse user = userService.getCurrentUser(authentication.getName());

		return ResponseEntity.ok(user);
	}
}
