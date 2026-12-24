
package com.apihub.core.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.apihub.core.entity.Invoice;

public interface InvoiceRepository extends JpaRepository<Invoice, Long> {

    List<Invoice> findBySubscriptionId(Long subscriptionId);

    Optional<Invoice> findByInvoiceNumber(String invoiceNumber);

    boolean existsBySubscriptionIdAndBillingPeriodStartAndBillingPeriodEnd(
            Long subscriptionId,
            java.time.LocalDateTime billingPeriodStart,
            java.time.LocalDateTime billingPeriodEnd
    );
}
