package com.apihub.core.dto;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import com.apihub.core.entity.Payment;

public class PaymentResponse {

	private Long id;
	private Long invoiceId;
	private String paymentReference;
	private String gatewayOrderId;
	private String razorpayKeyId;
	private BigDecimal amount;
	private String currency;
	private String status;
	private String paymentMethod;
	private String failureReason;
	private LocalDateTime createdAt;
	private LocalDateTime paidAt;

	public PaymentResponse(Payment payment) {
		this.id = payment.getId();
		this.invoiceId = payment.getInvoice().getId();
		this.paymentReference = payment.getPaymentReference();
		this.gatewayOrderId = payment.getGatewayOrderId();
		this.amount = payment.getAmount();
		this.currency = payment.getCurrency();
		this.status = payment.getStatus();
		this.paymentMethod = payment.getPaymentMethod();
		this.failureReason = payment.getFailureReason();
		this.createdAt = payment.getCreatedAt();
		this.paidAt = payment.getPaidAt();
	}

	public Long getId() {
		return id;
	}

	public Long getInvoiceId() {
		return invoiceId;
	}

	public String getPaymentReference() {
		return paymentReference;
	}

	public String getGatewayOrderId() {
		return gatewayOrderId;
	}

	public String getRazorpayKeyId() {
		return razorpayKeyId;
	}

	public BigDecimal getAmount() {
		return amount;
	}

	public String getCurrency() {
		return currency;
	}

	public String getStatus() {
		return status;
	}

	public String getPaymentMethod() {
		return paymentMethod;
	}

	public String getFailureReason() {
		return failureReason;
	}

	public LocalDateTime getCreatedAt() {
		return createdAt;
	}

	public LocalDateTime getPaidAt() {
		return paidAt;
	}

	public void setRazorpayKeyId(String razorpayKeyId) {
		this.razorpayKeyId = razorpayKeyId;
	}
}
