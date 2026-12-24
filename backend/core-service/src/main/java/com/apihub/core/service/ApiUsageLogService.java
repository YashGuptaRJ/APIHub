package com.apihub.core.service;
import com.apihub.core.service.ApiKeyService;
import com.apihub.core.dto.UsageBillResponse;
import com.apihub.core.entity.Subscription;
import com.apihub.core.repository.SubscriptionRepository;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;

import com.apihub.core.dto.UsageAnalyticsResponse;
import com.apihub.core.entity.ApiKey;
import com.apihub.core.entity.ApiUsageLog;
import com.apihub.core.repository.ApiUsageLogRepository;
import com.apihub.core.repository.ApiKeyRepository;
import java.math.BigDecimal;
import java.math.RoundingMode;
@Service
public class ApiUsageLogService {

    private final ApiUsageLogRepository usageLogRepository;
    private final ApiKeyRepository apiKeyRepository;
    private final ApiKeyService apiKeyService;
    private final SubscriptionRepository subscriptionRepository;

    public ApiUsageLogService(
            ApiUsageLogRepository usageLogRepository,
            ApiKeyRepository apiKeyRepository,
            ApiKeyService apiKeyService,
            SubscriptionRepository subscriptionRepository
) {

        this.usageLogRepository = usageLogRepository;
        this.apiKeyRepository = apiKeyRepository;
        this.apiKeyService= apiKeyService;
        this.subscriptionRepository=subscriptionRepository;
    }

    //1. API Key search hogi.
   // 2. Endpoint aur request status set hoga.
   //3. Current timestamp save hoga.
   // 4. Usage record database mein store hoga.

//    public ApiUsageLog logApiUsage(String keyValue, String endpoint, String status) {
//
//    apiKeyService.validateApiKey(keyValue);
//
//
//                  ApiKey apiKey = apiKeyRepository.findByKeyValue(keyValue)
//                                                  .orElseThrow(() -> new RuntimeException("API Key not found"));
//
//                     ApiUsageLog usageLog = new ApiUsageLog();
//
//                   usageLog.setEndpoint(endpoint);
//                   usageLog.setRequestTime(LocalDateTime.now());
//                   usageLog.setStatus(status);
//                   usageLog.setApiKey(apiKey);
//
//          return usageLogRepository.save(usageLog);
//    }
//

    /*- Pehle API Key validate hogi.
- Current requests count honge.
- Plan ki request limit check hogi.
- Limit cross hone par request reject hogi.
- Limit ke andar hone par usage log save hoga.*/

     public ApiUsageLog logApiUsage( String keyValue, String endpoint, String status) {

        // Validate API Key and Subscription
        apiKeyService.validateApiKey(keyValue);

        // Fetch API Key with Subscription and Plan
        ApiKey apiKey = apiKeyRepository
                .findByKeyValueWithSubscriptionAndPlan(keyValue)
                .orElseThrow(() -> new RuntimeException("API Key not found"));

        // Get current request count
        long currentRequests =
                usageLogRepository.countByApiKeySubscriptionId(  apiKey.getSubscription().getId());

        // Get plan request limit
//        long requestLimit =
//                apiKey.getSubscription().getPlan().getRequestLimit();

        // Check request limit
//        if (currentRequests >= requestLimit) {
//            throw new RuntimeException("API Request Limit Exceeded");
//        }



        // Save usage log
        ApiUsageLog usageLog = new ApiUsageLog();
        usageLog.setEndpoint(endpoint);
        usageLog.setRequestTime(LocalDateTime.now());
        usageLog.setStatus(status);
        usageLog.setApiKey(apiKey);

        return usageLogRepository.save(usageLog);
    }

         public List<ApiUsageLog> getUsageHistory(Long apiKeyId, String userEmail) {

                   ApiKey apiKey = apiKeyRepository.findByIdWithSubscriptionAndUser(apiKeyId)
                                                   .orElseThrow(() -> new RuntimeException("API Key not found"));

          if (!apiKey.getSubscription().getUser().getEmail().equals(userEmail)) {
                          throw new RuntimeException("You are not the owner of this API Key");
                                                                                                }

           return usageLogRepository.findByApiKeyId(apiKeyId);}



         public long getTotalRequests(Long apiKeyId, String userEmail) {

        // First verify API Key ownership
        ApiKey apiKey = apiKeyRepository.findByIdWithSubscriptionAndUser(apiKeyId)
                                        .orElseThrow(() -> new RuntimeException("API Key not found"));

        if (!apiKey.getSubscription().getUser().getEmail().equals(userEmail)) {
            throw new RuntimeException("You are not the owner of this API Key");
        }

        // Count total requests
        return usageLogRepository.countByApiKeyId(apiKeyId);
    }




         public long getSuccessfulRequests(Long apiKeyId, String userEmail) {

        verifyApiKeyOwnership(apiKeyId, userEmail);

        return usageLogRepository.countByApiKeyIdAndStatus(apiKeyId, "SUCCESS");
    }



    public long getFailedRequests(Long apiKeyId, String userEmail) {

        verifyApiKeyOwnership(apiKeyId, userEmail);

        return usageLogRepository.countByApiKeyIdAndStatus(apiKeyId, "FAILED");
    }



    private void verifyApiKeyOwnership(Long apiKeyId, String userEmail) {

        ApiKey apiKey = apiKeyRepository.findByIdWithSubscriptionAndUser(apiKeyId)
                .orElseThrow(() -> new RuntimeException("API Key not found"));

        if (!apiKey.getSubscription().getUser().getEmail().equals(userEmail)) {
            throw new RuntimeException("You are not the owner of this API Key");}

    }


    public UsageAnalyticsResponse getUsageAnalytics(Long apiKeyId, String userEmail) {

        verifyApiKeyOwnership(apiKeyId, userEmail);

        long totalRequests = usageLogRepository.countByApiKeyId(apiKeyId);

        long successfulRequests = usageLogRepository.countByApiKeyIdAndStatus(apiKeyId, "SUCCESS");

        long failedRequests = usageLogRepository.countByApiKeyIdAndStatus(apiKeyId, "FAILED");

        return new UsageAnalyticsResponse( totalRequests, successfulRequests, failedRequests);

    }


          public UsageBillResponse calculateUsageBill(Long subscriptionId, String userEmail) {

    // 1. Fetch subscription with Plan and User
               Subscription subscription = subscriptionRepository.findByIdWithPlan(subscriptionId)
            .orElseThrow(() -> new RuntimeException("Subscription not found"));

       //  Verify subscription ownership
       if (!subscription.getUser().getEmail().equals(userEmail)) {
               throw new RuntimeException(  "You are not the owner of this subscription");
                                                                                           }

       //  Get total requests across all API keys
          long totalRequests = usageLogRepository.countByApiKeySubscriptionId(subscriptionId);

      // 4. Get plan details
                BigDecimal planPrice = subscription.getPlan().getPrice();

            long includedRequests = subscription.getPlan().getRequestLimit();

            BigDecimal chargeRate = subscription.getPlan().getExtraChargePerThousandRequests();

             // 5. Calculate extra requests
             long extraRequests = Math.max(0, totalRequests - includedRequests);

           // 6. Calculate extra charge
               BigDecimal extraCharge = BigDecimal.ZERO;

               if (extraRequests > 0) {

                     BigDecimal extraRequestBlocks = BigDecimal.valueOf(extraRequests)
                           .divide(BigDecimal.valueOf(1000), 0, RoundingMode.CEILING);

                        extraCharge = extraRequestBlocks.multiply(chargeRate);
                                                                                  }

                      // 7. Calculate total bill
                      BigDecimal totalBill = planPrice.add(extraCharge);

                // 8. Return billing response
              return new UsageBillResponse(
                     planPrice,
                     totalRequests,
                     includedRequests,
                     extraRequests,
                     extraCharge,
                     totalBill
                                  );
                                        }




}
