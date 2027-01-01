package com.apihub.core.dto;

import java.math.BigDecimal;

public record RemotePlanResponse(
        Long id,
        String planName,
        Integer requestLimit,
        Integer durationDays,
        BigDecimal price,
        BigDecimal extraChargePerThousandRequests,
        Long apiId
) {
}