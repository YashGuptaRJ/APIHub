
package com.apihub.core.controller;
import org.springframework.http.MediaType;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Value;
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

	@Value("${razorpay.key.id}")
	private String razorpayKeyId;

	public PaymentController(PaymentService paymentService) {
		this.paymentService = paymentService;
	}

	@PostMapping("/initiate/{invoiceId}")
	@PreAuthorize("hasRole('USER')")
	public ResponseEntity<PaymentResponse> initiatePayment(@PathVariable Long invoiceId,
			@RequestHeader("Idempotency-Key") String idempotencyKey, Authentication authentication) {

		Payment payment = paymentService.initiatePayment(invoiceId, authentication.getName(), idempotencyKey);

		PaymentResponse response = new PaymentResponse(payment);
		response.setRazorpayKeyId(razorpayKeyId);

		return ResponseEntity.status(HttpStatus.CREATED).body(response);
	}

	@GetMapping("/history/{invoiceId}")
	@PreAuthorize("hasRole('USER')")
	public ResponseEntity<List<PaymentResponse>> getPaymentHistory(@PathVariable Long invoiceId,
			Authentication authentication) {

		List<PaymentResponse> payments = paymentService.getMyPayments(invoiceId, authentication.getName()).stream()
				.map(PaymentResponse::new).collect(Collectors.toList());

		return ResponseEntity.ok(payments);
	}

	@PostMapping("/verify/{paymentId}")
	@PreAuthorize("hasRole('USER')")
	public ResponseEntity<PaymentResponse> verifyPayment(@PathVariable Long paymentId,
			@RequestParam("razorpay_order_id") String razorpayOrderId,
			@RequestParam("razorpay_payment_id") String razorpayPaymentId,
			@RequestParam("razorpay_signature") String razorpaySignature, Authentication authentication) {

		Payment payment = paymentService.verifyPayment(paymentId, authentication.getName(), razorpayOrderId,
				razorpayPaymentId, razorpaySignature);

		return ResponseEntity.ok(new PaymentResponse(payment));
	}
	
	@PostMapping(value = "/webhook", consumes = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<String> handleRazorpayWebhook(@RequestBody String payload,
			@RequestHeader("X-Razorpay-Signature") String signature,
			@RequestHeader("X-Razorpay-Event-Id") String eventId) {

		paymentService.processWebhook(payload, signature, eventId);

		return ResponseEntity.ok("Webhook processed successfully");
	}
}
