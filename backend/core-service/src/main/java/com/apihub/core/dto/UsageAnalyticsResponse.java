package com.apihub.core.dto;

public class UsageAnalyticsResponse {

    private long totalRequests;
    private long successfulRequests;
    private long failedRequests;

    public UsageAnalyticsResponse(long totalRequests,
                                  long successfulRequests,
                                  long failedRequests) {
        this.totalRequests = totalRequests;
        this.successfulRequests = successfulRequests;
        this.failedRequests = failedRequests;
    }

    public long getTotalRequests() {
        return totalRequests;
    }

    public long getSuccessfulRequests() {
        return successfulRequests;
    }

    public long getFailedRequests() {
        return failedRequests;
    }
}
