package com.apihub.core.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import com.apihub.core.entity.Plan;
import com.apihub.core.service.PlanService;

@RestController
@RequestMapping("/api/apis/{apiId}/plans")
public class PlanController {

    private final PlanService planService;

    public PlanController(PlanService planService) {
        this.planService = planService;
    }

    @PostMapping
    @PreAuthorize("hasRole('API_PROVIDER')")
    public ResponseEntity<Plan> createPlan(
            @PathVariable Long apiId,
            @RequestBody Plan plan) {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        String providerEmail = authentication.getName();

        Plan savedPlan = planService.createPlan(
                apiId, plan, providerEmail);

        return ResponseEntity.ok(savedPlan);
    }
    
       @GetMapping
       public ResponseEntity<List<Plan>> getPlans(@PathVariable Long apiId) {

            List<Plan> plans = planService.getPlansByApiId(apiId);

            return ResponseEntity.ok(plans);
      }
       
       @GetMapping("/{planId}")
       public ResponseEntity<Plan> getPlanById(
               @PathVariable Long apiId,
               @PathVariable Long planId) {

           Plan plan = planService.getPlanById(planId);

           return ResponseEntity.ok(plan);
       }
       
       
                @PutMapping("/{planId}")
                @PreAuthorize("hasRole('API_PROVIDER')")
                public ResponseEntity<Plan> updatePlan(
                                                           @PathVariable Long apiId,
                                                           @PathVariable Long planId,
                                                           @RequestBody  Plan updatedPlan) {

           Authentication authentication =
                  SecurityContextHolder.getContext().getAuthentication();

           String providerEmail = authentication.getName();

           Plan plan = planService.updatePlan(apiId, planId, updatedPlan, providerEmail);

           return ResponseEntity.ok(plan);
       }
                
                
                
                @DeleteMapping("/{planId}")
                @PreAuthorize("hasRole('API_PROVIDER')")
                public ResponseEntity<String> deletePlan(
                        @PathVariable Long apiId,
                        @PathVariable Long planId) {

                    Authentication authentication =
                            SecurityContextHolder.getContext().getAuthentication();

                    String providerEmail = authentication.getName();

                    planService.deletePlan(apiId, planId, providerEmail);

                    return ResponseEntity.ok("Plan deleted successfully");
                }
       
}