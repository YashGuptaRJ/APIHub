
package com.apihub.core.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;

import com.apihub.core.repository.SubscriptionRepository;
import com.apihub.core.repository.UserRepository;
import com.apihub.core.entity.Plan;
import com.apihub.core.entity.Subscription;
import com.apihub.core.entity.User;
import com.apihub.core.repository.PlanRepository;

@Service
public class SubscriptionService {

    private final SubscriptionRepository subscriptionRepository;
    private final UserRepository userRepository;
    private final PlanRepository planRepository;

    public SubscriptionService(
            SubscriptionRepository subscriptionRepository,
            UserRepository userRepository,
            PlanRepository planRepository){

            this.subscriptionRepository = subscriptionRepository;
            this.userRepository = userRepository;
            this.planRepository = planRepository;
    }
    // - Create Subscription
    //- Get My Subscriptions
    //- Cancel Subscription
//Teen methods banayi hai 
      public Subscription createSubscription(Long planId, String userEmail) {

                 User user = userRepository.findByEmail(userEmail)
                               .orElseThrow(() -> new RuntimeException("User not found"));

                 Plan plan = planRepository.findById(planId)
                               .orElseThrow(() -> new RuntimeException("Plan not found"));

                 Subscription subscription = new Subscription();

                   subscription.setUser(user);
                   subscription.setPlan(plan);

                  LocalDateTime startDate =LocalDateTime.now();

                  subscription.setStartDate(startDate);

                  subscription.setEndDate(startDate.plusDays(plan.getDurationDays()));

                  subscription.setStatus("ACTIVE");

                  return subscriptionRepository.save(subscription);

      }

         //method Jisse logged-in consumer apni saari subscriptions dekh sake.
      
           public List<Subscription> getMySubscriptions(String userEmail) {

                   User user = userRepository.findByEmail(userEmail)
                               .orElseThrow(() -> new RuntimeException("User not found"));

                return subscriptionRepository.findByUserId(user.getId());
}
           
           
           
           
           //Ismein 3 validations hain:
          // 1. Subscription exist honi chahiye.
          // 2. Sirf subscription ka owner hi cancel kar sakta hai.
          // 3. Sirf ACTIVE subscription cancel ho sakti hai.
           

             public void cancelSubscription(Long subscriptionId, String userEmail) {

                     User user = userRepository.findByEmail(userEmail)
                                  .orElseThrow(() -> new RuntimeException("User not found"));

                 Subscription subscription = subscriptionRepository.findById(subscriptionId)
                		                     .orElseThrow(() -> new RuntimeException("Subscription not found"));

                 
            if (!subscription.getUser().getId().equals(user.getId())) {
                        throw new RuntimeException("You are not the owner of this subscription");
                                                                                                   }
            

            if (!subscription.getStatus().equals("ACTIVE")){
                    throw new RuntimeException("Only ACTIVE subscriptions can be cancelled");  }

            
             subscription.setStatus("CANCELLED"); 
             subscriptionRepository.save(subscription);
            
}
             
             
             


    
    
}

