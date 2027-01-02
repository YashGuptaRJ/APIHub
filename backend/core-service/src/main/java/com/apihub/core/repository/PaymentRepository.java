
package com.apihub.core.repository;

import java.util.List;
import java.util.Optional;

import jakarta.persistence.LockModeType;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.Query;

import com.apihub.core.entity.Payment;

public interface PaymentRepository extends JpaRepository<Payment, Long> {

    List<Payment> findByInvoiceId(Long invoiceId);

    Optional<Payment> findByPaymentReference(String paymentReference);

    List<Payment> findByStatus(String status);

    Optional<Payment> findByGatewayOrderId(String gatewayOrderId);

    boolean existsByInvoiceIdAndStatus(Long invoiceId, String status);

    Optional<Payment> findByIdempotencyKey(String idempotencyKey);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT p FROM Payment p WHERE p.id = :paymentId")
    Optional<Payment> findByIdWithLock(
            @Param("paymentId") Long paymentId);

    // Find and lock an existing payment for an invoice
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Payment> findFirstByInvoiceIdAndStatusOrderByIdDesc(
            Long invoiceId, String status);

    // Scalar query: finds the owner without loading stale entities before the lock
    @Query("SELECT p.invoice.subscription.user.email FROM Payment p WHERE p.gatewayOrderId = :orderId")
    Optional<String> findOwnerEmailByGatewayOrderId(@Param("orderId") String orderId);
}