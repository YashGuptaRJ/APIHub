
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
import com.apihub.core.entity.RazorpayWebhookEvent;
import com.apihub.core.entity.Subscription;

import com.apihub.core.exception.ApiNotFoundException;
import com.apihub.core.exception.BadGatewayException;
import com.apihub.core.exception.BadRequestException;
import com.apihub.core.exception.ConflictException;

import com.apihub.core.repository.InvoiceRepository;
import com.apihub.core.repository.PaymentRepository;
import com.apihub.core.repository.RazorpayWebhookEventRepository;

@Service
public class PaymentService {

	private final PaymentRepository paymentRepository;
	private final InvoiceRepository invoiceRepository;
	private final RazorpayClient razorpayClient;
	private final RazorpayWebhookEventRepository webhookEventRepository;
	private final SubscriptionServiceClient subscriptionServiceClient;

	@Value("${razorpay.webhook.secret}")
	private String razorpayWebhookSecret;

	@Value("${razorpay.key.secret}")
	private String razorpayKeySecret;

	public PaymentService(PaymentRepository paymentRepository, InvoiceRepository invoiceRepository,
			RazorpayClient razorpayClient, RazorpayWebhookEventRepository webhookEventRepository,
			SubscriptionServiceClient subscriptionServiceClient) {

		this.paymentRepository = paymentRepository;
		this.invoiceRepository = invoiceRepository;
		this.razorpayClient = razorpayClient;
		this.subscriptionServiceClient = subscriptionServiceClient;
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

		Invoice invoice = invoiceRepository.findByIdWithLock(invoiceId)
				.orElseThrow(() -> new ApiNotFoundException("Invoice not found"));

		Subscription subscription = invoice.getSubscription();

		if (!subscription.getUser().getEmail().equals(userEmail)) {
			throw new AccessDeniedException("Access denied");
		}

		// Prevent payment for cancelled subscriptions
		if ("CANCELLED".equalsIgnoreCase(subscription.getStatus())) {
			throw new ConflictException("Cannot pay for a cancelled subscription");
		}

		if ("PAID".equalsIgnoreCase(invoice.getStatus())) {
			throw new ConflictException("Invoice is already paid");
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

			if (payment.getGatewayOrderId() != null) {
				return payment;
			}

			if (!"INITIATED".equalsIgnoreCase(payment.getStatus())) {
				throw new ConflictException("Payment cannot be initiated again");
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

		if (!"INITIATED".equalsIgnoreCase(payment.getStatus())) {
			throw new ConflictException("Payment cannot be verified in its current state");
		}

		if ("PAID".equalsIgnoreCase(invoice.getStatus())) {
			throw new ConflictException("Invoice is already paid");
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

		// Verify Order ID
		String fetchedOrderId = razorpayPayment.get("order_id");

		if (!payment.getGatewayOrderId().equals(fetchedOrderId)) {
			throw new BadRequestException("Payment order ID mismatch");
		}

		// Verify captured status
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

		// Mark Payment and Invoice Successful
		LocalDateTime now = LocalDateTime.now();

		payment.setGatewayPaymentId(razorpayPaymentId);
		payment.setStatus("SUCCESS");
		payment.setPaidAt(now);

		invoice.setStatus("PAID");
		invoice.setPaidAt(now);

		// Activate only PENDING subscriptions.
		// Never reactivate a CANCELLED subscription automatically.
		activateSubscriptionAfterPayment(subscription);

		paymentRepository.save(payment);
		invoiceRepository.save(invoice);

		return payment;
	}

	// Activate subscription only after successful payment
	private void activateSubscriptionAfterPayment(Subscription subscription) {

	    if ("PENDING".equalsIgnoreCase(subscription.getStatus())) {
	        subscriptionServiceClient.activateSubscription(subscription.getId());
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
	@Transactional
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

		// Duplicate event protection
		if (webhookEventRepository.existsByEventId(eventId)) {
			return;
		}

		try {

			JSONObject webhook = new JSONObject(payload);

			String eventType = webhook.getString("event");

			// Record unsupported events without processing payment data
			if (!"payment.captured".equals(eventType) && !"payment.failed".equals(eventType)) {

				saveWebhookEvent(eventId, eventType);
				return;
			}

			JSONObject paymentEntity = webhook.getJSONObject("payload").getJSONObject("payment")
					.getJSONObject("entity");

			String orderId = paymentEntity.optString("order_id", null);

			String gatewayPaymentId = paymentEntity.optString("id", null);

			if (orderId == null || orderId.isBlank()) {
				throw new BadRequestException("Webhook order ID missing");
			}

			// Find payment by Razorpay Order ID
			Payment existingPayment = paymentRepository.findByGatewayOrderId(orderId)
					.orElseThrow(() -> new ApiNotFoundException("Payment not found for Razorpay order"));

			// Lock payment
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

				if ("PAID".equalsIgnoreCase(invoice.getStatus()) && !"SUCCESS".equalsIgnoreCase(payment.getStatus())) {

					throw new ConflictException("Invoice already paid by another payment");
				}

				if (!"SUCCESS".equalsIgnoreCase(payment.getStatus())) {

					LocalDateTime now = LocalDateTime.now();

					payment.setGatewayPaymentId(gatewayPaymentId);
					payment.setStatus("SUCCESS");
					payment.setPaidAt(now);

					payment.setPaymentMethod(paymentEntity.optString("method", null));

					invoice.setStatus("PAID");
					invoice.setPaidAt(now);

					// Do not reactivate cancelled subscriptions
					activateSubscriptionAfterPayment(subscription);

					paymentRepository.save(payment);
					invoiceRepository.save(invoice);
				}
			}

			// Handle failed payment
			else if ("payment.failed".equals(eventType)) {

				if (!"SUCCESS".equalsIgnoreCase(payment.getStatus()) && !"PAID".equalsIgnoreCase(invoice.getStatus())) {

					payment.setStatus("FAILED");

					payment.setFailureReason(paymentEntity.optString("error_description", "Payment failed"));

					paymentRepository.save(payment);
				}
			}

			// Save processed webhook event
			saveWebhookEvent(eventId, eventType);

		} catch (ArithmeticException e) {

			throw new BadRequestException("Invalid webhook payment amount");

		} catch (org.json.JSONException e) {

			throw new BadRequestException("Invalid Razorpay webhook payload");
		}
	}

	// Save webhook event for duplicate protection
	private void saveWebhookEvent(String eventId, String eventType) {

		RazorpayWebhookEvent webhookEvent = new RazorpayWebhookEvent();

		webhookEvent.setEventId(eventId);
		webhookEvent.setEventType(eventType);

		webhookEventRepository.saveAndFlush(webhookEvent);
	}
}
