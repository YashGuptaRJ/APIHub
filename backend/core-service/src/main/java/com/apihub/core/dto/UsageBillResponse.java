
package com.apihub.core.dto;

import java.math.BigDecimal;

public class UsageBillResponse {

    private BigDecimal planPrice;

    private long totalRequests;

    private long includedRequests;

    private long extraRequests;

    private BigDecimal extraCharge;

    private BigDecimal totalBill;

    public UsageBillResponse(
            BigDecimal planPrice,
            long totalRequests,
            long includedRequests,
            long extraRequests,
            BigDecimal extraCharge,
            BigDecimal totalBill) {

        this.planPrice = planPrice;
        this.totalRequests = totalRequests;
        this.includedRequests = includedRequests;
        this.extraRequests = extraRequests;
        this.extraCharge = extraCharge;
        this.totalBill = totalBill;
    }

    public BigDecimal getPlanPrice() {
        return planPrice;
    }

    public long getTotalRequests() {
        return totalRequests;
    }

    public long getIncludedRequests() {
        return includedRequests;
    }

    public long getExtraRequests() {
        return extraRequests;
    }

    public BigDecimal getExtraCharge() {
        return extraCharge;
    }

    public BigDecimal getTotalBill() {
        return totalBill;
    }
}
