package com.apihub.core.service;
import com.apihub.core.exception.BadRequestException;
import org.springframework.security.access.AccessDeniedException;
import com.apihub.core.exception.ApiNotFoundException;
import com.apihub.core.exception.ConflictException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.apihub.core.entity.Invoice;
import com.apihub.core.entity.Payment;
import com.apihub.core.repository.InvoiceRepository;
import com.apihub.core.repository.PaymentRepository;

@Service
public class PaymentService {

	private final PaymentRepository paymentRepository;
	private final InvoiceRepository invoiceRepository;

	public PaymentService(PaymentRepository paymentRepository, InvoiceRepository invoiceRepository) {
		this.paymentRepository = paymentRepository;
		this.invoiceRepository = invoiceRepository;
	}

	@Transactional
	public Payment initiatePayment(Long invoiceId, String userEmail, String idempotencyKey) {

		if (idempotencyKey == null || idempotencyKey.isBlank()) {
			throw new BadRequestException("Idempotency key is required");
		}

		if (idempotencyKey.length() > 100) {
			throw new BadRequestException("Idempotency key cannot exceed 100 characters");
		}

		Invoice invoice = invoiceRepository.findByIdWithLock(invoiceId)
			    .orElseThrow(() -> new ApiNotFoundException("Invoice not found"));

		if (!invoice.getSubscription().getUser().getEmail().equals(userEmail)) {
			throw new AccessDeniedException("Access denied");
		}

		// Check whether this request was already processed
		var existingPayment = paymentRepository.findByIdempotencyKey(idempotencyKey);

		if (existingPayment.isPresent()) {

			Payment payment = existingPayment.get();

			if (!payment.getInvoice().getId().equals(invoiceId)) {
				throw new ConflictException("Idempotency key has already been used for another invoice");
			}

			return payment;
		}

		if ("PAID".equalsIgnoreCase(invoice.getStatus())) {
			throw new ConflictException("Invoice is already paid");
		}

		if (paymentRepository.existsByInvoiceIdAndStatus(invoiceId, "INITIATED")) {
			throw new ConflictException("A payment is already in progress for this invoice");
		}

		Payment payment = new Payment();

		payment.setInvoice(invoice);
		payment.setPaymentReference("PAY-" + UUID.randomUUID());
		payment.setIdempotencyKey(idempotencyKey);
		payment.setAmount(invoice.getTotalAmount());
		payment.setCurrency(invoice.getCurrency());
		payment.setStatus("INITIATED");

		return paymentRepository.save(payment);
	}

	@Transactional(readOnly = true)
	public List<Payment> getMyPayments(Long invoiceId, String userEmail) {

		Invoice invoice = invoiceRepository.findById(invoiceId)
				  .orElseThrow(() -> new ApiNotFoundException("Invoice not found"));

		if (!invoice.getSubscription().getUser().getEmail().equals(userEmail)) {
			throw new AccessDeniedException("Access denied");
		}

		return paymentRepository.findByInvoiceId(invoiceId);
	}

	// Mark payment as successful
	@Transactional
	public Payment markPaymentSuccessful(Long paymentId, String userEmail) {

		Payment payment = paymentRepository.findByIdWithLock(paymentId)
		        .orElseThrow(() -> new ApiNotFoundException("Payment not found"));

		Invoice invoice = payment.getInvoice();

		if (!invoice.getSubscription().getUser().getEmail().equals(userEmail)) {
			throw new AccessDeniedException("Access denied");
		}

		// Repeated success request is idempotent
		if ("SUCCESS".equalsIgnoreCase(payment.getStatus()) && "PAID".equalsIgnoreCase(invoice.getStatus())) {
			return payment;
		}

		if (!"INITIATED".equalsIgnoreCase(payment.getStatus())) {
			throw new ConflictException("Payment cannot be marked successful");
		}

		if ("PAID".equalsIgnoreCase(invoice.getStatus())) {
			throw new ConflictException("Invoice is already paid");
		}

		LocalDateTime now = LocalDateTime.now();

		payment.setStatus("SUCCESS");
		payment.setPaidAt(now);

		invoice.setStatus("PAID");
		invoice.setPaidAt(now);

		paymentRepository.save(payment);
		invoiceRepository.save(invoice);

		return payment;
	}

	// Mark payment as failed
	@Transactional
	public Payment markPaymentFailed(Long paymentId, String userEmail, String failureReason) {

		if (failureReason == null || failureReason.isBlank()) {
			throw new BadRequestException("Failure reason is required");
		}

		if (failureReason.length() > 500) {
			throw new BadRequestException("Failure reason cannot exceed 500 characters");
		}

		Payment payment = paymentRepository.findByIdWithLock(paymentId)
				.orElseThrow(() -> new ApiNotFoundException("Payment not found"));

		Invoice invoice = payment.getInvoice();

		if (!invoice.getSubscription().getUser().getEmail().equals(userEmail)) {
			throw new AccessDeniedException("Access denied");
		}

		if ("FAILED".equalsIgnoreCase(payment.getStatus())) {
			return payment;
		}

		if (!"INITIATED".equalsIgnoreCase(payment.getStatus())) {
			throw new ConflictException("Payment cannot be marked failed");
		}

		payment.setStatus("FAILED");
		payment.setFailureReason(failureReason);

		return paymentRepository.save(payment);
	}
}
