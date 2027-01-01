package com.apihub.core.dto;

import java.math.BigDecimal;

public record RemotePlanRequest(
        String planName,
        Integer requestLimit,
        Integer durationDays,
        BigDecimal price,
        BigDecimal extraChargePerThousandRequests,
        Long apiId
) {
}