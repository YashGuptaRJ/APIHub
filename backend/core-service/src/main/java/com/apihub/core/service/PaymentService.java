
package com.apihub.core.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import com.razorpay.Order;
import com.razorpay.RazorpayClient;
import com.razorpay.RazorpayException;
import com.razorpay.Utils;

import com.apihub.core.entity.Invoice;
import com.apihub.core.entity.Payment;

import com.apihub.core.entity.Subscription;

import com.apihub.core.exception.ApiNotFoundException;
import com.apihub.core.exception.BadGatewayException;
import com.apihub.core.exception.BadRequestException;
import com.apihub.core.exception.ConflictException;

import com.apihub.core.repository.InvoiceRepository;
import com.apihub.core.repository.PaymentRepository;
import com.apihub.core.repository.RazorpayWebhookEventRepository;
import com.apihub.core.repository.UserRepository;

@Service
public class PaymentService {

	private final PaymentRepository paymentRepository;
	private final InvoiceRepository invoiceRepository;
	private final RazorpayClient razorpayClient;
	private final RazorpayWebhookEventRepository webhookEventRepository;
	private final UserRepository userRepository;

	@Value("${razorpay.webhook.secret}")
	private String razorpayWebhookSecret;

	@Value("${razorpay.key.secret}")
	private String razorpayKeySecret;

	private static final String REVIEW_REQUIRED = "REVIEW_REQUIRED";

	public PaymentService(PaymentRepository paymentRepository, InvoiceRepository invoiceRepository,
			RazorpayClient razorpayClient, RazorpayWebhookEventRepository webhookEventRepository,
			UserRepository userRepository) {

		this.userRepository = userRepository;
		this.paymentRepository = paymentRepository;
		this.invoiceRepository = invoiceRepository;
		this.razorpayClient = razorpayClient;
		this.webhookEventRepository = webhookEventRepository;
	}

	// Initiate Razorpay Payment
	@Transactional
	public Payment initiatePayment(Long invoiceId, String userEmail, String idempotencyKey) {

		if (idempotencyKey == null || idempotencyKey.isBlank()) {
			throw new BadRequestException("Idempotency key is required");
		}

		if (idempotencyKey.length() > 100) {
			throw new BadRequestException("Idempotency key cannot exceed 100 characters");
		}

		lockUser(userEmail);

		Invoice invoice = invoiceRepository.findByIdWithLock(invoiceId)
				.orElseThrow(() -> new ApiNotFoundException("Invoice not found"));

		Subscription subscription = invoice.getSubscription();

		if (!subscription.getUser().getEmail().equals(userEmail)) {
			throw new AccessDeniedException("Access denied");
		}

		if ("CANCELLED".equalsIgnoreCase(subscription.getStatus())) {
			throw new ConflictException("Cannot pay for a cancelled subscription");
		}

		if ("PAID".equalsIgnoreCase(invoice.getStatus())) {
			throw new ConflictException("Invoice is already paid");
		}

		if (!isAwaitingPayment(invoice, subscription)) {
			throw new ConflictException("Only a pending subscription and invoice can be paid");
		}

		if (invoice.getTotalAmount() == null || invoice.getTotalAmount().signum() <= 0) {
			throw new BadRequestException("Invalid invoice amount");
		}

		// Check existing idempotency key
		var existingPayment = paymentRepository.findByIdempotencyKey(idempotencyKey);

		if (existingPayment.isPresent()) {

			Payment payment = paymentRepository.findByIdWithLock(existingPayment.get().getId())
					.orElseThrow(() -> new ApiNotFoundException("Payment not found"));

			if (!payment.getInvoice().getId().equals(invoiceId)) {
				throw new ConflictException("Idempotency key already used for another invoice");
			}

			// Only INITIATED payments can be reused
			if (!"INITIATED".equalsIgnoreCase(payment.getStatus())) {
				throw new ConflictException("Payment cannot be initiated again");
			}

			if (payment.getGatewayOrderId() != null) {
				return payment;
			}

			return createRazorpayOrder(payment);
		}

		// Reuse existing INITIATED payment if available
		var pendingPayment = paymentRepository.findFirstByInvoiceIdAndStatusOrderByIdDesc(invoiceId, "INITIATED");

		if (pendingPayment.isPresent()) {

			Payment payment = pendingPayment.get();

			if (payment.getGatewayOrderId() != null) {
				return payment;
			}

			payment.setIdempotencyKey(idempotencyKey);
			payment.setAmount(invoice.getTotalAmount());
			payment.setCurrency(invoice.getCurrency());

			payment = paymentRepository.saveAndFlush(payment);

			return createRazorpayOrder(payment);
		}

		// Create new payment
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

	// Create Razorpay Order
	private Payment createRazorpayOrder(Payment payment) {

		try {
			long amountInPaise = payment.getAmount().movePointRight(2).longValueExact();

			if (amountInPaise <= 0) {
				throw new BadGatewayException("Invalid payment amount");
			}

			if (payment.getCurrency() == null || payment.getCurrency().isBlank()) {
				throw new BadGatewayException("Invalid payment currency");
			}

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

	// Get Logged-in User Payment History
	@Transactional(readOnly = true)
	public List<Payment> getMyPayments(Long invoiceId, String userEmail) {

		Invoice invoice = invoiceRepository.findById(invoiceId)
				.orElseThrow(() -> new ApiNotFoundException("Invoice not found"));

		if (!invoice.getSubscription().getUser().getEmail().equals(userEmail)) {
			throw new AccessDeniedException("Access denied");
		}

		return paymentRepository.findByInvoiceId(invoiceId);
	}

	// Verify Razorpay Payment
	@Transactional
	public Payment verifyPayment(Long paymentId, String userEmail, String razorpayOrderId, String razorpayPaymentId,
			String razorpaySignature) {

		if (razorpayOrderId == null || razorpayOrderId.isBlank() || razorpayPaymentId == null
				|| razorpayPaymentId.isBlank() || razorpaySignature == null || razorpaySignature.isBlank()) {

			throw new BadRequestException("Razorpay payment details are required");
		}

		lockUser(userEmail);

		Payment payment = paymentRepository.findByIdWithLock(paymentId)
				.orElseThrow(() -> new ApiNotFoundException("Payment not found"));

		Invoice invoice = payment.getInvoice();
		Subscription subscription = invoice.getSubscription();

		if (!subscription.getUser().getEmail().equals(userEmail)) {
			throw new AccessDeniedException("Access denied");
		}

		if (payment.getGatewayOrderId() == null || !payment.getGatewayOrderId().equals(razorpayOrderId)) {

			throw new BadRequestException("Razorpay order does not match");
		}

		// Idempotent verification
		if ("SUCCESS".equalsIgnoreCase(payment.getStatus()) && "PAID".equalsIgnoreCase(invoice.getStatus())
				&& razorpayPaymentId.equals(payment.getGatewayPaymentId())) {

			return payment;
		}

		if (REVIEW_REQUIRED.equals(payment.getStatus()) && razorpayPaymentId.equals(payment.getGatewayPaymentId())) {

			return payment;
		}

		if (!"INITIATED".equalsIgnoreCase(payment.getStatus())) {
			throw new ConflictException("Payment cannot be verified in its current state");
		}

		// Verify Razorpay Checkout Signature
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

		// Fetch actual payment from Razorpay
		com.razorpay.Payment razorpayPayment;

		try {
			razorpayPayment = razorpayClient.payments.fetch(razorpayPaymentId);

		} catch (RazorpayException e) {
			throw new BadGatewayException("Unable to verify payment with Razorpay");
		}

		String fetchedOrderId = razorpayPayment.get("order_id");

		if (!payment.getGatewayOrderId().equals(fetchedOrderId)) {
			throw new BadRequestException("Payment order ID mismatch");
		}

		String gatewayStatus = razorpayPayment.get("status");

		if (!"captured".equalsIgnoreCase(gatewayStatus)) {
			throw new ConflictException("Razorpay payment has not been captured");
		}

		// Verify Amount and Currency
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

		if (!isAwaitingPayment(invoice, subscription)) {
			return holdForReview(payment, razorpayPaymentId);
		}

		LocalDateTime now = LocalDateTime.now();

		payment.setGatewayPaymentId(razorpayPaymentId);
		payment.setStatus("SUCCESS");
		payment.setPaidAt(now);

		invoice.setStatus("PAID");
		invoice.setPaidAt(now);

		activateSubscriptionAfterPayment(subscription, now);

		paymentRepository.save(payment);
		invoiceRepository.save(invoice);

		return payment;
	}

	private void lockUser(String email) {

		userRepository.findByEmailForUpdate(email).orElseThrow(() -> new AccessDeniedException("Access denied"));
	}

	private boolean isAwaitingPayment(Invoice invoice, Subscription subscription) {

		return "PENDING".equalsIgnoreCase(invoice.getStatus()) && "PENDING".equalsIgnoreCase(subscription.getStatus());
	}

	// Money was captured for something no longer payable: record it, activate
	// nothing
	private Payment holdForReview(Payment payment, String gatewayPaymentId) {

		payment.setGatewayPaymentId(gatewayPaymentId);
		payment.setStatus(REVIEW_REQUIRED);
		payment.setFailureReason("Paid after the subscription or invoice stopped being payable. Refund required.");

		return paymentRepository.save(payment);
	}

	// Activate subscription only after successful payment
	private void activateSubscriptionAfterPayment(Subscription subscription, LocalDateTime now) {

		if ("PENDING".equalsIgnoreCase(subscription.getStatus())) {

			subscription.setStartDate(now);
			subscription.setEndDate(now.plusDays(subscription.getPlan().getDurationDays()));

			subscription.setStatus("ACTIVE");
		}
	}

	// Disable old manual simulation endpoints
	@Deprecated
	public Payment markPaymentSuccessful(Long paymentId, String userEmail) {

		throw new BadRequestException("Manual payment success is disabled");
	}

	@Deprecated
	public Payment markPaymentFailed(Long paymentId, String userEmail, String failureReason) {

		throw new BadRequestException("Manual payment failure is disabled");
	}

	// Razorpay Webhook Processing

	// Razorpay Webhook Processing
	@Transactional(isolation = Isolation.READ_COMMITTED)
	public void processWebhook(String payload, String signature, String eventId) {

		if (payload == null || payload.isBlank() || signature == null || signature.isBlank() || eventId == null
				|| eventId.isBlank()) {

			throw new BadRequestException("Invalid webhook request");
		}

		// Verify Webhook Signature
		try {
			Utils.verifyWebhookSignature(payload, signature, razorpayWebhookSecret);

		} catch (RazorpayException e) {
			throw new BadRequestException("Invalid webhook signature");
		}

		try {

			JSONObject webhook = new JSONObject(payload);
			String eventType = webhook.getString("event");

			// Atomically claim the event.
			// Duplicate events return 0 and are ignored.
			int claimed = webhookEventRepository.claimEvent(eventId, eventType);

			if (claimed == 0) {
				return;
			}

			// Unsupported events are recorded and acknowledged.
			if (!"payment.captured".equals(eventType) && !"payment.failed".equals(eventType)) {
				return;
			}

			JSONObject paymentEntity = webhook.getJSONObject("payload").getJSONObject("payment")
					.getJSONObject("entity");

			String orderId = paymentEntity.optString("order_id", null);
			String gatewayPaymentId = paymentEntity.optString("id", null);

			if (orderId == null || orderId.isBlank()) {
				throw new BadRequestException("Webhook order ID missing");
			}

			// Lock owner first
			String ownerEmail = paymentRepository.findOwnerEmailByGatewayOrderId(orderId)
					.orElseThrow(() -> new ApiNotFoundException("Payment not found for Razorpay order"));

			lockUser(ownerEmail);

			Payment existingPayment = paymentRepository.findByGatewayOrderId(orderId)
					.orElseThrow(() -> new ApiNotFoundException("Payment not found for Razorpay order"));

			Payment payment = paymentRepository.findByIdWithLock(existingPayment.getId())
					.orElseThrow(() -> new ApiNotFoundException("Payment not found"));

			Invoice invoice = payment.getInvoice();
			Subscription subscription = invoice.getSubscription();

			// Handle captured payment
			if ("payment.captured".equals(eventType)) {

				if (gatewayPaymentId == null || gatewayPaymentId.isBlank()) {
					throw new BadRequestException("Webhook payment ID missing");
				}

				long actualAmount = paymentEntity.getLong("amount");

				long expectedAmount = payment.getAmount().movePointRight(2).longValueExact();

				String actualCurrency = paymentEntity.optString("currency", "");

				if (payment.getCurrency() == null || invoice.getCurrency() == null || actualAmount != expectedAmount
						|| !payment.getCurrency().equalsIgnoreCase(actualCurrency)
						|| !invoice.getCurrency().equalsIgnoreCase(actualCurrency)) {

					throw new BadRequestException("Webhook payment amount or currency mismatch");
				}

				// Preserve terminal payment states
				if ("SUCCESS".equalsIgnoreCase(payment.getStatus())) {

					// Already successful. Do nothing.

				} else if (REVIEW_REQUIRED.equalsIgnoreCase(payment.getStatus())) {

					// Preserve REVIEW_REQUIRED. Never auto-activate.

				} else if (!isAwaitingPayment(invoice, subscription)) {

					payment.setPaymentMethod(paymentEntity.optString("method", null));

					holdForReview(payment, gatewayPaymentId);

				} else {

					LocalDateTime now = LocalDateTime.now();

					payment.setGatewayPaymentId(gatewayPaymentId);
					payment.setStatus("SUCCESS");
					payment.setPaidAt(now);
					payment.setPaymentMethod(paymentEntity.optString("method", null));

					invoice.setStatus("PAID");
					invoice.setPaidAt(now);

					activateSubscriptionAfterPayment(subscription, now);

					paymentRepository.save(payment);
					invoiceRepository.save(invoice);
				}
			}

			// Handle failed payment
			else if ("payment.failed".equals(eventType)) {

				if (!"SUCCESS".equalsIgnoreCase(payment.getStatus())
						&& !REVIEW_REQUIRED.equalsIgnoreCase(payment.getStatus())
						&& !"PAID".equalsIgnoreCase(invoice.getStatus())) {

					payment.setStatus("FAILED");

					payment.setFailureReason(paymentEntity.optString("error_description", "Payment failed"));

					paymentRepository.save(payment);
				}
			}

		} catch (ArithmeticException e) {

			throw new BadRequestException("Invalid webhook payment amount");

		} catch (org.json.JSONException e) {

			throw new BadRequestException("Invalid Razorpay webhook payload");
		}
	}


	// Save processed webhook event

}
