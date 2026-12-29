
package com.apihub.core.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.razorpay.Order;
import com.razorpay.RazorpayClient;
import com.razorpay.RazorpayException;
import com.razorpay.Utils;

import com.apihub.core.entity.Invoice;
import com.apihub.core.entity.Payment;
import com.apihub.core.exception.ApiNotFoundException;
import com.apihub.core.exception.BadGatewayException;
import com.apihub.core.exception.BadRequestException;
import com.apihub.core.exception.ConflictException;
import com.apihub.core.repository.InvoiceRepository;
import com.apihub.core.repository.PaymentRepository;

@Service
public class PaymentService {

	private final PaymentRepository paymentRepository;
	private final InvoiceRepository invoiceRepository;
	private final RazorpayClient razorpayClient;

	@Value("${razorpay.key.secret}")
	private String razorpayKeySecret;

	public PaymentService(PaymentRepository paymentRepository, InvoiceRepository invoiceRepository,
			RazorpayClient razorpayClient) {

		this.paymentRepository = paymentRepository;
		this.invoiceRepository = invoiceRepository;
		this.razorpayClient = razorpayClient;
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

		if ("PAID".equalsIgnoreCase(invoice.getStatus())) {
			throw new ConflictException("Invoice is already paid");
		}

		if (invoice.getTotalAmount() == null || invoice.getTotalAmount().signum() <= 0) {
			throw new BadRequestException("Invalid invoice amount");
		}

		// Check whether this idempotency key was already used
		var existingPayment = paymentRepository.findByIdempotencyKey(idempotencyKey);

		if (existingPayment.isPresent()) {

			Payment payment = paymentRepository.findByIdWithLock(existingPayment.get().getId())
					.orElseThrow(() -> new ApiNotFoundException("Payment not found"));

			if (!payment.getInvoice().getId().equals(invoiceId)) {
				throw new ConflictException("Idempotency key already used for another invoice");
			}

			if (payment.getGatewayOrderId() != null) {
				return payment;
			}

			if (!"INITIATED".equalsIgnoreCase(payment.getStatus())) {
				throw new ConflictException("Payment cannot be initiated again");
			}

			return createRazorpayOrder(payment);
		}

		// Reuse an existing legacy INITIATED payment if available
		var pendingPayment = paymentRepository.findFirstByInvoiceIdAndStatusOrderByIdDesc(invoiceId, "INITIATED");

		if (pendingPayment.isPresent()) {

			Payment payment = pendingPayment.get();

			if (payment.getGatewayOrderId() != null) {
				throw new ConflictException("A payment is already in progress for this invoice");
			}

			payment.setIdempotencyKey(idempotencyKey);
			payment.setAmount(invoice.getTotalAmount());
			payment.setCurrency(invoice.getCurrency());

			payment = paymentRepository.saveAndFlush(payment);

			return createRazorpayOrder(payment);
		}

		// Create a new payment only when no pending payment exists
		Payment payment = new Payment();

		payment.setInvoice(invoice);
		payment.setPaymentReference("PAY-" + UUID.randomUUID());
		payment.setIdempotencyKey(idempotencyKey);
		payment.setAmount(invoice.getTotalAmount());
		payment.setCurrency(invoice.getCurrency());
		payment.setStatus("INITIATED");

		payment = paymentRepository.saveAndFlush(payment);

		return createRazorpayOrder(payment);
	}

	private Payment createRazorpayOrder(Payment payment) {

		try {
			long amountInPaise = payment.getAmount().movePointRight(2).longValueExact();

			JSONObject options = new JSONObject();

			options.put("amount", amountInPaise);
			options.put("currency", payment.getCurrency());
			options.put("receipt", payment.getPaymentReference());

			Order order = razorpayClient.orders.create(options);

			payment.setGatewayOrderId(order.get("id"));

			return paymentRepository.save(payment);

		} catch (RazorpayException | ArithmeticException e) {
			throw new BadGatewayException("Unable to create Razorpay order");
		}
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


	@Transactional
	public Payment verifyPayment(Long paymentId, String userEmail, String razorpayOrderId, String razorpayPaymentId,
			String razorpaySignature) {

		if (razorpayOrderId == null || razorpayOrderId.isBlank() || razorpayPaymentId == null
				|| razorpayPaymentId.isBlank() || razorpaySignature == null || razorpaySignature.isBlank()) {
			throw new BadRequestException("Razorpay payment details are required");
		}

		Payment payment = paymentRepository.findByIdWithLock(paymentId)
				.orElseThrow(() -> new ApiNotFoundException("Payment not found"));

		Invoice invoice = payment.getInvoice();

		if (!invoice.getSubscription().getUser().getEmail().equals(userEmail)) {
			throw new AccessDeniedException("Access denied");
		}

		if (payment.getGatewayOrderId() == null || !payment.getGatewayOrderId().equals(razorpayOrderId)) {
			throw new BadRequestException("Razorpay order does not match");
		}

		if ("SUCCESS".equalsIgnoreCase(payment.getStatus()) && "PAID".equalsIgnoreCase(invoice.getStatus())
				&& razorpayPaymentId.equals(payment.getGatewayPaymentId())) {
			return payment;
		}

		if (!"INITIATED".equalsIgnoreCase(payment.getStatus())) {
			throw new ConflictException("Payment cannot be verified in its current state");
		}

		if ("PAID".equalsIgnoreCase(invoice.getStatus())) {
			throw new ConflictException("Invoice is already paid");
		}

		// Step 1: Verify checkout signature
		try {
			JSONObject attributes = new JSONObject();
			attributes.put("razorpay_order_id", payment.getGatewayOrderId());
			attributes.put("razorpay_payment_id", razorpayPaymentId);
			attributes.put("razorpay_signature", razorpaySignature);

			boolean valid = Utils.verifyPaymentSignature(attributes, razorpayKeySecret);

			if (!valid) {
				throw new BadRequestException("Invalid Razorpay payment signature");
			}

		} catch (RazorpayException e) {
			throw new BadRequestException("Razorpay signature verification failed");
		}

		// Step 2: Fetch actual payment details from Razorpay
		com.razorpay.Payment razorpayPayment;

		try {
			razorpayPayment = razorpayClient.payments.fetch(razorpayPaymentId);
		} catch (RazorpayException e) {
			throw new BadGatewayException("Unable to verify payment with Razorpay");
		}

		// Step 3: Verify payment belongs to the expected order
		String fetchedOrderId = razorpayPayment.get("order_id");

		if (!payment.getGatewayOrderId().equals(fetchedOrderId)) {
			throw new BadRequestException("Payment order ID mismatch");
		}

		// Step 4: Verify actual captured status
		String gatewayStatus = razorpayPayment.get("status");

		if (!"captured".equalsIgnoreCase(gatewayStatus)) {
			throw new ConflictException("Razorpay payment has not been captured");
		}

		// Step 5: Verify amount and currency
		try {
			long expectedAmount = payment.getAmount().movePointRight(2).longValueExact();

			long invoiceAmount = invoice.getTotalAmount().movePointRight(2).longValueExact();

			long actualAmount = ((Number) razorpayPayment.get("amount")).longValue();

			String actualCurrency = razorpayPayment.get("currency");

			if (expectedAmount != invoiceAmount || expectedAmount != actualAmount) {
				throw new BadRequestException("Payment amount mismatch");
			}

			if (payment.getCurrency() == null || invoice.getCurrency() == null || actualCurrency == null
					|| !payment.getCurrency().equalsIgnoreCase(invoice.getCurrency())
					|| !payment.getCurrency().equalsIgnoreCase(actualCurrency)) {
				throw new BadRequestException("Payment currency mismatch");
			}

		} catch (ArithmeticException e) {
			throw new BadRequestException("Invalid payment amount");
		}

		// Step 6: Mark payment and invoice as paid
		LocalDateTime now = LocalDateTime.now();

		payment.setGatewayPaymentId(razorpayPaymentId);
		payment.setStatus("SUCCESS");
		payment.setPaidAt(now);

		invoice.setStatus("PAID");
		invoice.setPaidAt(now);

		paymentRepository.save(payment);
		invoiceRepository.save(invoice);

		return payment;
	}

	// Disable old manual simulation endpoints.
	// Only verified Razorpay payments can be marked successful.

	@Deprecated
	public Payment markPaymentSuccessful(Long paymentId, String userEmail) {
		throw new BadRequestException("Manual payment success is disabled");
	}

	@Deprecated
	public Payment markPaymentFailed(Long paymentId, String userEmail, String failureReason) {
		throw new BadRequestException("Manual payment failure is disabled");
	}
}
