package com.apihub.core.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.apihub.core.entity.Payment;

public interface PaymentRepository extends JpaRepository<Payment, Long> {

	// invoice ke saare payment attempts.
	List<Payment> findByInvoiceId(Long invoiceId);

	// internal payment reference se payment search
	Optional<Payment> findByPaymentReference(String paymentReference);

	// SUCCESS, FAILED ya INITIATED payments.
	List<Payment> findByStatus(String status);

	// Razorpay order se payment search
	Optional<Payment> findByGatewayOrderId(String gatewayOrderId);

	//Spring Data JPA automatically SQL existence check  karega.
	boolean existsByInvoiceIdAndStatus(Long invoiceId, String status);

	// Find payment using idempotency key
	Optional<Payment> findByIdempotencyKey(String idempotencyKey);
}
