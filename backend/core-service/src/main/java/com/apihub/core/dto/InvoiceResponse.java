
package com.apihub.core.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.apihub.core.entity.Invoice;

public class InvoiceResponse {

    private Long id;
    private String invoiceNumber;
    private Long subscriptionId;

    private BigDecimal planPrice;
    private Long totalRequests;
    private Long includedRequests;
    private Long extraRequests;

    private BigDecimal extraCharge;
    private BigDecimal totalAmount;

    private String currency;
    private String status;

    private LocalDateTime billingPeriodStart;
    private LocalDateTime billingPeriodEnd;
    private LocalDateTime generatedAt;
    private LocalDateTime paidAt;

    public InvoiceResponse(Invoice invoice) {
        this.id = invoice.getId();
        this.invoiceNumber = invoice.getInvoiceNumber();
        this.subscriptionId = invoice.getSubscription().getId();

        this.planPrice = invoice.getPlanPrice();
        this.totalRequests = invoice.getTotalRequests();
        this.includedRequests = invoice.getIncludedRequests();
        this.extraRequests = invoice.getExtraRequests();

        this.extraCharge = invoice.getExtraCharge();
        this.totalAmount = invoice.getTotalAmount();

        this.currency = invoice.getCurrency();
        this.status = invoice.getStatus();

        this.billingPeriodStart = invoice.getBillingPeriodStart();
        this.billingPeriodEnd = invoice.getBillingPeriodEnd();
        this.generatedAt = invoice.getGeneratedAt();
        this.paidAt = invoice.getPaidAt();
    }

    public Long getId() { return id; }
    public String getInvoiceNumber() { return invoiceNumber; }
    public Long getSubscriptionId() { return subscriptionId; }
    public BigDecimal getPlanPrice() { return planPrice; }
    public Long getTotalRequests() { return totalRequests; }
    public Long getIncludedRequests() { return includedRequests; }
    public Long getExtraRequests() { return extraRequests; }
    public BigDecimal getExtraCharge() { return extraCharge; }
    public BigDecimal getTotalAmount() { return totalAmount; }
    public String getCurrency() { return currency; }
    public String getStatus() { return status; }
    public LocalDateTime getBillingPeriodStart() { return billingPeriodStart; }
    public LocalDateTime getBillingPeriodEnd() { return billingPeriodEnd; }
    public LocalDateTime getGeneratedAt() { return generatedAt; }
    public LocalDateTime getPaidAt() { return paidAt; }
}
