package com.apihub.core.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.apihub.core.entity.RazorpayWebhookEvent;

public interface RazorpayWebhookEventRepository
        extends JpaRepository<RazorpayWebhookEvent, Long> {

    boolean existsByEventId(String eventId);
}