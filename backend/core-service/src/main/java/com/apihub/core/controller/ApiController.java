package com.apihub.core.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.apihub.core.entity.Api;
import com.apihub.core.service.ApiService;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import org.springframework.security.access.prepost.PreAuthorize;
@RestController
@RequestMapping("/api/apis")
public class ApiController {

    private final ApiService apiService;

    public ApiController(ApiService apiService) {
        this.apiService = apiService;
    }

    
 // Publish a new API
    @PreAuthorize("hasRole('API_PROVIDER')")
    @PostMapping
    public ResponseEntity<Api> publishApi(@RequestBody Api api) {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        String providerEmail = authentication.getName();

        Api savedApi = apiService.publishApi(api, providerEmail);

        return ResponseEntity.ok(savedApi);
    }
    
//    // Publish a new API
//    @PreAuthorize("hasRole('API_PROVIDER')")
//    @PostMapping
//    public ResponseEntity<Api> publishApi(@RequestBody Api api) {
//
//        Api savedApi = apiService.publishApi(api);
//
//        return ResponseEntity.ok(savedApi);
//    
//    }
    
    
     
     @PreAuthorize("hasRole('ADMIN')")
     @GetMapping("/pending")
      public ResponseEntity<List<Api>> getPendingApis() {

      List<Api> apis = apiService.getPendingApis();

      return ResponseEntity.ok(apis);
         }

     
     @PreAuthorize("hasRole('ADMIN')")
     @PutMapping("/{id}/approve")
     public ResponseEntity<Api> approveApi(@PathVariable Long id) {

      Api approvedApi = apiService.approveApi(id);

     return ResponseEntity.ok(approvedApi);
    }
     
     
 
        @PreAuthorize("hasRole('ADMIN')")
        @PutMapping("/{id}/reject")
        public ResponseEntity<Api> rejectApi(@PathVariable Long id) {

        Api rejectedApi = apiService.rejectApi(id);

         return ResponseEntity.ok(rejectedApi);
           }


        @GetMapping
        public ResponseEntity<List<Api>> getApprovedApis() {

                  List<Api> apis = apiService.getApprovedApis();
               return ResponseEntity.ok(apis);
           }


            @GetMapping("/search")
            public ResponseEntity<List<Api>> searchApprovedApis(
            @RequestParam String name) {
          
               List<Api> apis = apiService.searchApprovedApis(name);

                 return ResponseEntity.ok(apis);
                                                       }


           @GetMapping("/category/{category}")
              public ResponseEntity<List<Api>> getApprovedApisByCategory(
                                                                          @PathVariable String category) {

                       List<Api> apis = apiService.getApprovedApisByCategory(category);

                  return ResponseEntity.ok(apis);
                                                         }

          //api provider sirf apni apis dekh sakega
           @GetMapping("/my-apis")
           @PreAuthorize("hasRole('API_PROVIDER')")
           public ResponseEntity<List<Api>> getMyApis() {

               Authentication authentication =
                       SecurityContextHolder.getContext().getAuthentication();

               String providerEmail = authentication.getName();

               List<Api> apis = apiService.getMyApis(providerEmail);

               return ResponseEntity.ok(apis);
           }
           
           
           
           @PutMapping("/{id}")
           @PreAuthorize("hasRole('API_PROVIDER')")
           public ResponseEntity<Api> updateMyApi(
                   @PathVariable Long id,
                   @RequestBody Api api){

           Authentication authentication =
                       SecurityContextHolder.getContext().getAuthentication();

                         String providerEmail = authentication.getName();

                        Api updatedApi = apiService.updateMyApi(id, api, providerEmail);

                       return ResponseEntity.ok(updatedApi);
                      }
           
           
           
           @DeleteMapping("/{id}")
           @PreAuthorize("hasRole('API_PROVIDER')")
           public ResponseEntity<String> deleteMyApi(@PathVariable Long id) {

               Authentication authentication =
                       SecurityContextHolder.getContext().getAuthentication();

               String providerEmail = authentication.getName();

               apiService.deleteMyApi(id, providerEmail);

               return ResponseEntity.ok("API deleted successfully");
           }
 
}