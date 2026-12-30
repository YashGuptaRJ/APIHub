
package com.apihub.core.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class SubscriptionResponse {

    private Long subscriptionId;
    private Long planId;
    private String planName;

    private Long apiId;
    private String apiName;

    private BigDecimal planPrice;
    private Integer requestLimit;
    private Integer durationDays;
    private BigDecimal extraChargePerThousandRequests;

    private LocalDateTime startDate;
    private LocalDateTime endDate;
    private String status;

    public Long getSubscriptionId() {
        return subscriptionId;
    }

    public void setSubscriptionId(Long subscriptionId) {
        this.subscriptionId = subscriptionId;
    }

    public Long getPlanId() {
        return planId;
    }

    public void setPlanId(Long planId) {
        this.planId = planId;
    }

    public String getPlanName() {
        return planName;
    }

    public void setPlanName(String planName) {
        this.planName = planName;
    }

    public Long getApiId() {
        return apiId;
    }

    public void setApiId(Long apiId) {
        this.apiId = apiId;
    }

    public String getApiName() {
        return apiName;
    }

    public void setApiName(String apiName) {
        this.apiName = apiName;
    }

    public BigDecimal getPlanPrice() {
        return planPrice;
    }

    public void setPlanPrice(BigDecimal planPrice) {
        this.planPrice = planPrice;
    }

    public Integer getRequestLimit() {
        return requestLimit;
    }

    public void setRequestLimit(Integer requestLimit) {
        this.requestLimit = requestLimit;
    }

    public Integer getDurationDays() {
        return durationDays;
    }

    public void setDurationDays(Integer durationDays) {
        this.durationDays = durationDays;
    }

    public BigDecimal getExtraChargePerThousandRequests() {
        return extraChargePerThousandRequests;
    }

    public void setExtraChargePerThousandRequests(BigDecimal extraChargePerThousandRequests) {
        this.extraChargePerThousandRequests = extraChargePerThousandRequests;
    }

    public LocalDateTime getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDateTime startDate) {
        this.startDate = startDate;
    }

    public LocalDateTime getEndDate() {
        return endDate;
    }

    public void setEndDate(LocalDateTime endDate) {
        this.endDate = endDate;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
