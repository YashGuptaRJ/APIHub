
package com.apihub.core.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.apihub.core.entity.RazorpayWebhookEvent;

public interface RazorpayWebhookEventRepository
        extends JpaRepository<RazorpayWebhookEvent, Long> {

    @Modifying
    @Query(value = """
            INSERT INTO razorpay_webhook_events
                (event_id, event_type, received_at)
            VALUES
                (:eventId, :eventType, CURRENT_TIMESTAMP)
            ON DUPLICATE KEY UPDATE id = id
            """, nativeQuery = true)
    int claimEvent(
            @Param("eventId") String eventId,
            @Param("eventType") String eventType);
}
