package com.apihub.core.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;

import com.apihub.core.entity.ApiKey;
import com.apihub.core.entity.Subscription;
import com.apihub.core.entity.User;
import com.apihub.core.repository.ApiKeyRepository;
import com.apihub.core.repository.SubscriptionRepository;
import com.apihub.core.repository.UserRepository;

@Service
public class ApiKeyService {

	  private final ApiKeyRepository apiKeyRepository; //Generated API Key database mein save/search karega.
	  private final SubscriptionRepository subscriptionRepository; //Check karega ki subscription exist karti hai ya nahi.
	  private final UserRepository userRepository; //Logged-in consumer ki identity verify karega.


	    public ApiKeyService( ApiKeyRepository apiKeyRepository,SubscriptionRepository subscriptionRepository,
	            UserRepository userRepository){

	          this.apiKeyRepository = apiKeyRepository;
	          this.subscriptionRepository = subscriptionRepository;
	          this.userRepository = userRepository;
	    }




	    //Generating unique api key
	    public ApiKey generateApiKey(Long subscriptionId, String userEmail) {

	                 User  user   = userRepository.findByEmail(userEmail)
	                                    .orElseThrow(() -> new RuntimeException("User not found"));


	        Subscription subscription = subscriptionRepository.findByIdAndUserId(subscriptionId, user.getId())
	                                    .orElseThrow(() -> new RuntimeException("Subscription not found or you are not the owner"));


	            if (!subscription.getStatus().equals("ACTIVE")) {
	                      throw new RuntimeException("Subscription is not ACTIVE");
	                 }



	           if (subscription.getEndDate().isBefore(LocalDateTime.now())) {
	                        throw new RuntimeException("Subscription has expired");
	                     }


	                   ApiKey apiKey = new ApiKey();

	              apiKey.setKeyValue("APIHUB-" + UUID.randomUUID());//Abhi hum UUID-based key generate kar rahe h
	              apiKey.setStatus("ACTIVE");
	              apiKey.setCreatedAt(LocalDateTime.now());
                  apiKey.setSubscription(subscription);

	            return apiKeyRepository.save(apiKey);
	    }




         //Ab consumer apni subscription ki generated API Keys dekh sakega.
         public List<ApiKey> getMyApiKeys(Long subscriptionId, String userEmail) {

                         User user = userRepository.findByEmail(userEmail)
                                           .orElseThrow(() -> new RuntimeException("User not found"));

                                     subscriptionRepository.findByIdAndUserId(subscriptionId, user.getId())
                                     .orElseThrow(() -> new RuntimeException("Subscription not found or you are not the owner"));

                        return apiKeyRepository.findBySubscriptionId(subscriptionId);
                                                                                         }

         //Agar consumer apni API Key use nahi karna chahta ya security reason se disable karna chahta hai,
         //toh woh key deactivate kar sakta hai

        public void deactivateApiKey(Long apiKeyId, String userEmail) {

                           User user = userRepository.findByEmail(userEmail)
                                       .orElseThrow(() -> new RuntimeException("User not found"));

                           ApiKey apiKey = apiKeyRepository.findByIdWithSubscriptionAndUser(apiKeyId)
        .orElseThrow(() -> new RuntimeException("API Key not found"));

                       if (!apiKey.getSubscription().getUser().getId().equals(user.getId())) {
                            throw new RuntimeException("You are not the owner of this API Key");
                                                                                                  }

                       if (!apiKey.getStatus().equals("ACTIVE")) {
                           throw new RuntimeException("API Key is already inactive");
                                                                                        }

                        apiKey.setStatus("INACTIVE");

                        apiKeyRepository.save(apiKey);
                   }



        //1. API Key database mein exist karti hai.
        //2. API Key ACTIVE hai.
       // 3. Linked Subscription ACTIVE hai.
        //4. Subscription expire nahi hui hai.
        public boolean validateApiKey(String keyValue) {

            ApiKey apiKey = apiKeyRepository.findByKeyValueWithSubscription(keyValue)
                    .orElseThrow(() -> new RuntimeException("Invalid API Key"));

                 if (!apiKey.getStatus().equals("ACTIVE")) {
                                               throw new RuntimeException("API Key is inactive");}


                Subscription subscription = apiKey.getSubscription();

                 if (!subscription.getStatus().equals("ACTIVE")) {
                                              throw new RuntimeException("Subscription is not active");}


                 if (subscription.getEndDate().isBefore(LocalDateTime.now())) {
                                                throw new RuntimeException("Subscription has expired");}


                return true;}


}
