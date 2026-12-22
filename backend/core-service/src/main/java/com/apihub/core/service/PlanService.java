package com.apihub.core.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.apihub.core.entity.Api;
import com.apihub.core.entity.Plan;
import com.apihub.core.entity.User;
import com.apihub.core.repository.ApiRepository;
import com.apihub.core.repository.PlanRepository;
import com.apihub.core.repository.UserRepository;

@Service
public class PlanService {

    private final PlanRepository planRepository;
    private final ApiRepository apiRepository;
    private final UserRepository userRepository;

    public PlanService(PlanRepository planRepository,
                       ApiRepository apiRepository,
                       UserRepository userRepository) {

        this.planRepository = planRepository;
        this.apiRepository = apiRepository;
        this.userRepository = userRepository;
    }

    public Plan createPlan(Long apiId, Plan plan, String providerEmail) {

        User provider = userRepository.findByEmail(providerEmail)
                .orElseThrow(() -> new RuntimeException("Provider not found"));

        Api api = apiRepository.findByIdAndProviderId(apiId, provider.getId())
                .orElseThrow(() -> new RuntimeException(
                        "API not found or you are not the owner"));

        if (!api.getStatus().equals("APPROVED")) {
            throw new RuntimeException(
                    "Plans can only be created for APPROVED APIs");
        }

        plan.setApi(api);

        return planRepository.save(plan);
    }
    
    
    //This ensures consumers can only view plans for approved APIs.
    public List<Plan> getPlansByApiId(Long apiId) {

        Api api = apiRepository.findById(apiId)
                .orElseThrow(() -> new RuntimeException("API not found"));

        if (!api.getStatus().equals("APPROVED")) {
            throw new RuntimeException("API is not approved");
        }

        return planRepository.findByApiId(apiId);
    }
    
    
       public Plan getPlanById(Long planId) {

        return planRepository.findById(planId)
                .orElseThrow(() -> new RuntimeException("Plan not found"));
       }
        
       
       
       
              public Plan updatePlan(Long apiId, Long planId, Plan updatedPlan, String providerEmail) {

                  User provider = userRepository.findByEmail(providerEmail)
                 .orElseThrow(() -> new RuntimeException("Provider not found"));

                 Api api = apiRepository.findByIdAndProviderId(apiId, provider.getId())
                .orElseThrow(() -> new RuntimeException(
                    "API not found or you are not the owner"));

              Plan existingPlan = planRepository.findByIdAndApiId(planId, apiId)
             .orElseThrow(() -> new RuntimeException("Plan not found"));

                    existingPlan.setPlanName(updatedPlan.getPlanName());
                     existingPlan.setPrice(updatedPlan.getPrice());
                    existingPlan.setRequestLimit(updatedPlan.getRequestLimit());
                    existingPlan.setDurationDays(updatedPlan.getDurationDays());

                   return planRepository.save(existingPlan);

       }
              
              
              //Provider exists
              //API belongs to the logged-in provider.
              //Plan belongs to that API.
              // then //delete the plan by the id
              public void deletePlan(Long apiId, Long planId, String providerEmail) {

            	    User provider = userRepository.findByEmail(providerEmail)
            	            .orElseThrow(() -> new RuntimeException("Provider not found"));

            	    apiRepository.findByIdAndProviderId(apiId, provider.getId())
            	            .orElseThrow(() -> new RuntimeException(
            	                    "API not found or you are not the owner"));

            	    Plan existingPlan = planRepository.findByIdAndApiId(planId, apiId)
            	            .orElseThrow(() -> new RuntimeException("Plan not found"));

            	    planRepository.delete(existingPlan);
            	}
              
              
       
       


}