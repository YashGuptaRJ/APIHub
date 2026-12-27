package com.apihub.core.controller;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import com.apihub.core.dto.PaymentResponse;
import com.apihub.core.entity.Payment;
import com.apihub.core.service.PaymentService;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {

	private final PaymentService paymentService;

	public PaymentController(PaymentService paymentService) {
		this.paymentService = paymentService;
	}

	@PostMapping("/initiate/{invoiceId}")
	@PreAuthorize("hasRole('USER')")
	public ResponseEntity<PaymentResponse> initiatePayment(@PathVariable Long invoiceId,
			@RequestHeader("Idempotency-Key") String idempotencyKey, Authentication authentication) {

		Payment payment = paymentService.initiatePayment(invoiceId, authentication.getName(), idempotencyKey);

		return ResponseEntity.status(HttpStatus.CREATED).body(new PaymentResponse(payment));
	}

	@GetMapping("/history/{invoiceId}")
	@PreAuthorize("hasRole('USER')")
	public ResponseEntity<List<PaymentResponse>> getPaymentHistory(@PathVariable Long invoiceId,
			Authentication authentication) {

		List<PaymentResponse> payments = paymentService.getMyPayments(invoiceId, authentication.getName()).stream()
				.map(PaymentResponse::new).collect(Collectors.toList());

		return ResponseEntity.ok(payments);
	}

	// Simulate successful payment
	@PutMapping("/{paymentId}/success")
	@PreAuthorize("hasRole('USER')")
	public ResponseEntity<PaymentResponse> markPaymentSuccessful(@PathVariable Long paymentId,
			Authentication authentication) {

		Payment payment = paymentService.markPaymentSuccessful(paymentId, authentication.getName());

		return ResponseEntity.ok(new PaymentResponse(payment));
	}

	// Simulate failed payment
	@PutMapping("/{paymentId}/fail")
	@PreAuthorize("hasRole('USER')")
	public ResponseEntity<PaymentResponse> markPaymentFailed(@PathVariable Long paymentId,
			@RequestParam(name = "failureReason", required = false) String failureReason, Authentication authentication) {

		Payment payment = paymentService.markPaymentFailed(paymentId, authentication.getName(), failureReason);

		return ResponseEntity.ok(new PaymentResponse(payment));
	}
}
