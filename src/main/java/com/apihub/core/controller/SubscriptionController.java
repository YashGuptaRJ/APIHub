
package com.apihub.core.controller;

import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.List;

import com.apihub.core.entity.Subscription;
import com.apihub.core.service.SubscriptionService;


      @RestController
      @RequestMapping("/api/subscriptions")
      public class SubscriptionController {

              private final SubscriptionService subscriptionService;

       //constructor
            public SubscriptionController(SubscriptionService subscriptionService) {
                              this.subscriptionService = subscriptionService;}
            
            //subscription create karne ka endPoint
         @PostMapping("/{planId}")  
         @PreAuthorize("hasRole('USER')")
         public ResponseEntity<Subscription> createSubscription( @PathVariable Long planId) {

        	    Authentication authentication =
        	                                   SecurityContextHolder.getContext().getAuthentication();

        	    String userEmail = authentication.getName();

        	    Subscription subscription = subscriptionService.createSubscription(planId, userEmail);

        	    return ResponseEntity.ok(subscription);
        	}
         
         
         @GetMapping
         @PreAuthorize("hasRole('USER')")
         public ResponseEntity<List<Subscription>> getMySubscriptions() {

             Authentication authentication =
                     SecurityContextHolder.getContext().getAuthentication();

             String userEmail = authentication.getName();

             List<Subscription> subscriptions =
                     subscriptionService.getMySubscriptions(userEmail);

             return ResponseEntity.ok(subscriptions);
         }
            
         
         @PutMapping("/{subscriptionId}/cancel")
         @PreAuthorize("hasRole('USER')")
         public ResponseEntity<String> cancelSubscription(
                 @PathVariable Long subscriptionId) {

             Authentication authentication =
                     SecurityContextHolder.getContext().getAuthentication();

             String userEmail = authentication.getName();

             subscriptionService.cancelSubscription(subscriptionId, userEmail);

             return ResponseEntity.ok("Subscription cancelled successfully");
         }
            
}
