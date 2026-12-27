
package com.apihub.core.service;

import java.time.LocalDateTime;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.apihub.core.dto.UsageBillResponse;
import com.apihub.core.entity.Invoice;
import com.apihub.core.entity.Subscription;
import com.apihub.core.exception.ConflictException;
import com.apihub.core.repository.InvoiceRepository;
import com.apihub.core.repository.SubscriptionRepository;
import java.util.List;
@Service
public class InvoiceService {

    private final InvoiceRepository invoiceRepository;
    private final SubscriptionRepository subscriptionRepository;
    private final ApiUsageLogService apiUsageLogService;

    public InvoiceService(
            InvoiceRepository invoiceRepository,
            SubscriptionRepository subscriptionRepository,
            ApiUsageLogService apiUsageLogService) {

        this.invoiceRepository = invoiceRepository;
        this.subscriptionRepository = subscriptionRepository;
        this.apiUsageLogService = apiUsageLogService;
    }

    @Transactional
    public Invoice generateInvoice(Long subscriptionId, String userEmail) {

        //  Fetch subscription
        Subscription subscription = subscriptionRepository
                .findByIdWithPlan(subscriptionId)
                .orElseThrow(() ->
                        new RuntimeException("Subscription not found"));

        //  Verify ownership
        if (!subscription.getUser().getEmail().equals(userEmail)) {
            throw new RuntimeException(
                    "You are not the owner of this subscription");
        }

        //  Define billing period
        LocalDateTime periodStart = subscription.getStartDate();
        LocalDateTime periodEnd = subscription.getEndDate();

        //  Prevent duplicate invoices
        boolean invoiceExists = invoiceRepository
                .existsBySubscriptionIdAndBillingPeriodStartAndBillingPeriodEnd(
                        subscriptionId, periodStart, periodEnd);

        if (invoiceExists) {
            throw new ConflictException(
                    "Invoice already exists for this billing period");
        }

        //  Calculate bill using existing service
        UsageBillResponse bill = apiUsageLogService
                .calculateUsageBill(subscriptionId, userEmail);

        // Create invoice
        Invoice invoice = new Invoice();

        invoice.setInvoiceNumber(
                "INV-" + UUID.randomUUID().toString().substring(0, 8)
        );

        invoice.setSubscription(subscription);

        invoice.setPlanPrice(bill.getPlanPrice());
        invoice.setTotalRequests(bill.getTotalRequests());
        invoice.setIncludedRequests(bill.getIncludedRequests());
        invoice.setExtraRequests(bill.getExtraRequests());
        invoice.setExtraCharge(bill.getExtraCharge());
        invoice.setTotalAmount(bill.getTotalBill());

        invoice.setCurrency("INR");
        invoice.setStatus("PENDING");

        invoice.setBillingPeriodStart(periodStart);
        invoice.setBillingPeriodEnd(periodEnd);

        invoice.setGeneratedAt(LocalDateTime.now());

        //  Save invoice
        return invoiceRepository.save(invoice);
    }



    @Transactional(readOnly = true)
    public List<Invoice> getMyInvoices(Long subscriptionId, String userEmail) {

        // Verify subscription ownership
        Subscription subscription = subscriptionRepository
                .findByIdWithPlan(subscriptionId)
                .orElseThrow(() ->
                        new RuntimeException("Subscription not found"));

        if (!subscription.getUser().getEmail().equals(userEmail)) {
            throw new RuntimeException(
                    "You are not the owner of this subscription");
        }

        // Fetch invoices for this subscription
        return invoiceRepository.findBySubscriptionId(subscriptionId);
    }
}
