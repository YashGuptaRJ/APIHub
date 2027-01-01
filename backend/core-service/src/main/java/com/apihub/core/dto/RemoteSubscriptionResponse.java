package com.apihub.core.dto;

import java.time.LocalDateTime;

public record RemoteSubscriptionResponse(
        Long id,
        Long userId,
        Long planId,
        String status,
        LocalDateTime startDate,
        LocalDateTime endDate,
        LocalDateTime createdAt
) {
}
