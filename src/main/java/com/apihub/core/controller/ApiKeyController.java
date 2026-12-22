package com.apihub.core.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

import com.apihub.core.entity.ApiKey;
import com.apihub.core.service.ApiKeyService;

@RestController
@RequestMapping("/api/keys")
public class ApiKeyController {

        private final ApiKeyService apiKeyService;

     
        public ApiKeyController(ApiKeyService apiKeyService) {
                  this.apiKeyService = apiKeyService;
               }
        

    @PostMapping("/generate/{subscriptionId}")
    @PreAuthorize("hasRole('USER')")
               public ResponseEntity<ApiKey> generateApiKey( @PathVariable Long subscriptionId) {

                   Authentication authentication =  SecurityContextHolder.getContext().getAuthentication();
                            String userEmail = authentication.getName();
                               ApiKey apiKey = apiKeyService.generateApiKey(subscriptionId, userEmail);

                    return ResponseEntity.ok(apiKey);
               }
    
    @GetMapping("/{subscriptionId}")
    @PreAuthorize("hasRole('USER')")
               public  ResponseEntity<List<ApiKey>> getMyApiKeys(@PathVariable Long subscriptionId) {

                Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

                             String userEmail = authentication.getName();

                         List<ApiKey> apiKeys =  apiKeyService.getMyApiKeys(subscriptionId, userEmail);

                 return ResponseEntity.ok(apiKeys);
          }
    

    @PutMapping("/{apiKeyId}/deactivate")
    @PreAuthorize("hasRole('USER')")
           public ResponseEntity<String> deactivateApiKey(@PathVariable Long apiKeyId) {
  
    	Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
                      String userEmail = authentication.getName();
                        apiKeyService.deactivateApiKey(apiKeyId, userEmail);

                      return ResponseEntity.ok("API Key deactivated successfully");
            }


}