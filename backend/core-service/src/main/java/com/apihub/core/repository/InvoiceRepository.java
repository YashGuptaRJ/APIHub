package com.apihub.core.repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.repository.query.Param;

import jakarta.persistence.LockModeType;

import org.springframework.data.jpa.repository.Query;

import com.apihub.core.entity.Invoice;

public interface InvoiceRepository extends JpaRepository<Invoice, Long> {

	List<Invoice> findBySubscriptionId(Long subscriptionId);

	Optional<Invoice> findByInvoiceNumber(String invoiceNumber);

	boolean existsBySubscriptionIdAndBillingPeriodStartAndBillingPeriodEnd(Long subscriptionId,
			LocalDateTime billingPeriodStart, java.time.LocalDateTime billingPeriodEnd);


	//PESSIMISTIC_WRITE: Database invoice row par write lock lagayega.
	//means Agar doosri transaction same invoice lock karna chahegi, toh pehli transaction complete hone ka wait karegi.
	@Lock(LockModeType.PESSIMISTIC_WRITE)
	@Query("SELECT i FROM Invoice i WHERE i.id = :invoiceId")
	Optional<Invoice> findByIdWithLock(@Param("invoiceId") Long invoiceId);
}
