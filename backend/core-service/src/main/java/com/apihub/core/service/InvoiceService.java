

package com.apihub.core.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.apihub.core.dto.UsageBillResponse;
import com.apihub.core.entity.Invoice;
import com.apihub.core.entity.Subscription;
import com.apihub.core.exception.ConflictException;
import com.apihub.core.repository.InvoiceRepository;
import com.apihub.core.repository.SubscriptionRepository;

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

        Subscription subscription = subscriptionRepository
                .findByIdWithPlan(subscriptionId)
                .orElseThrow(() ->
                        new RuntimeException("Subscription not found"));

        // Verify ownership.
        if (!subscription.getUser().getEmail().equals(userEmail)) {
            throw new AccessDeniedException(
                    "You are not the owner of this subscription");
        }

        // Only pending subscriptions can generate purchase invoices.
        if (!"PENDING".equalsIgnoreCase(subscription.getStatus())) {
            throw new ConflictException(
                    "Invoice generation is allowed only for pending subscriptions");
        }

        // Reuse existing invoice instead of creating duplicates.
        List<Invoice> existingInvoices =
                invoiceRepository.findBySubscriptionId(subscriptionId);

        if (!existingInvoices.isEmpty()) {

            Invoice existingInvoice = existingInvoices.get(0);

            if ("PAID".equalsIgnoreCase(existingInvoice.getStatus())) {
                throw new ConflictException(
                        "Subscription invoice is already paid");
            }

            return existingInvoice;
        }

        // Calculate billing.
        UsageBillResponse bill = apiUsageLogService
                .calculateUsageBill(subscriptionId, userEmail);

        LocalDateTime periodStart = subscription.getStartDate();
        LocalDateTime periodEnd = subscription.getEndDate();

        Invoice invoice = new Invoice();

        invoice.setInvoiceNumber(
                "INV-" + UUID.randomUUID().toString().substring(0, 8));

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

        return invoiceRepository.save(invoice);
    }

    @Transactional(readOnly = true)
    public List<Invoice> getMyInvoices(
            Long subscriptionId, String userEmail) {

        Subscription subscription = subscriptionRepository
                .findByIdWithPlan(subscriptionId)
                .orElseThrow(() ->
                        new RuntimeException("Subscription not found"));

        if (!subscription.getUser().getEmail().equals(userEmail)) {
            throw new AccessDeniedException("Access denied");
        }

        return invoiceRepository.findBySubscriptionId(subscriptionId);
    }
}
