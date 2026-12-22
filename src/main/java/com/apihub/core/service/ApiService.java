package com.apihub.core.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.apihub.core.entity.Api;
import com.apihub.core.exception.ApiNotFoundException;
import com.apihub.core.exception.ApiStatusException;
import com.apihub.core.repository.ApiRepository;
import com.apihub.core.repository.UserRepository;
import com.apihub.core.entity.User;
@Service
public class ApiService {
	
	private final UserRepository userRepository;
   
	private final ApiRepository apiRepository;

    public ApiService(ApiRepository apiRepository, UserRepository userRepository) {
        this.apiRepository = apiRepository;
        this.userRepository=userRepository;
    }
    
    public Api publishApi(Api api, String providerEmail) {

        User provider = userRepository.findByEmail(providerEmail)
                .orElseThrow(() -> new RuntimeException("Provider not found"));

        api.setProvider(provider);
        api.setStatus("PENDING");

        return apiRepository.save(api);
    }
    
    public List<Api> getMyApis(String providerEmail) {

        User provider = userRepository.findByEmail(providerEmail)
                .orElseThrow(() -> new RuntimeException("Provider not found"));

        return apiRepository.findByProviderId(provider.getId());
    }
    
    
    
    
    
    // Publish a new API
//    public Api publishApi(Api api) {
//
//        api.setStatus("PENDING");
//
//        return apiRepository.save(api);
//    }
//    
    public List<Api> getPendingApis() {
        return apiRepository.findByStatus("PENDING");
    }
    
    public Api approveApi(Long id) {

        Api api = apiRepository.findById(id)
        		.orElseThrow(() -> new ApiNotFoundException("API not found with ID: " + id));

        if (!"PENDING".equals(api.getStatus())) {
        	 throw new ApiStatusException(
             	    "Only PENDING APIs can be approved. Current status: " + api.getStatus()
             	);
        }
        
       

        api.setStatus("APPROVED");

        return apiRepository.save(api);
    }
    
       public Api rejectApi(Long id) {
        Api api = apiRepository.findById(id)
        		.orElseThrow(() -> new ApiNotFoundException("API not found with ID: " + id));

        if (!"PENDING".equals(api.getStatus())) {
        	throw new ApiStatusException(
        		    "Only PENDING APIs can be rejected. Current status: " + api.getStatus()
        		);
        }

        api.setStatus("REJECTED");

        return apiRepository.save(api);
               }
    
    
            public List<Api> getApprovedApis() {

                  return apiRepository.findByStatus("APPROVED");

                    }
    

            public List<Api> searchApprovedApis(String name) {
                  return apiRepository
                          .findByNameContainingIgnoreCaseAndStatus(name, "APPROVED");
                                  }


           public List<Api> getApprovedApisByCategory(String category) {
             return apiRepository
                                 .findByCategoryIgnoreCaseAndStatus(category, "APPROVED");
                                                                                                }
        
           
           
           public Api updateMyApi(Long apiId, Api updatedApi, String providerEmail) {

        	    User provider = userRepository.findByEmail(providerEmail)
        	            .orElseThrow(() -> new RuntimeException("Provider not found"));

        	    Api existingApi = apiRepository
        	            .findByIdAndProviderId(apiId, provider.getId())
        	            .orElseThrow(() -> new ApiNotFoundException(
        	                    "API not found or you are not the owner"));

        	    if (!existingApi.getStatus().equals("PENDING")) {
        	        throw new ApiStatusException(
        	                "Only PENDING APIs can be updated");
        	    }

        	    existingApi.setName(updatedApi.getName());
        	    existingApi.setDescription(updatedApi.getDescription());
        	    existingApi.setBaseUrl(updatedApi.getBaseUrl());
        	    existingApi.setCategory(updatedApi.getCategory());
        	    existingApi.setPrice(updatedApi.getPrice());

        	    return apiRepository.save(existingApi);
        	}
           
           public void deleteMyApi(Long apiId, String providerEmail) {

        	    User provider = userRepository.findByEmail(providerEmail)
        	            .orElseThrow(() -> new RuntimeException("Provider not found"));

        	    Api existingApi = apiRepository.findByIdAndProviderId(apiId, provider.getId())
        	            .orElseThrow(() -> new ApiNotFoundException(
        	                    "API not found or you are not the owner"));

        	    if (!existingApi.getStatus().equals("PENDING")) {
        	        throw new ApiStatusException(
        	                "Only PENDING APIs can be deleted");
        	    }

        	    apiRepository.delete(existingApi);
        	}    
           
            
           
           
           
           
           
           
           
           
           
    
    
    //ye testing k liye likha gaya tha for approving the request
//    public Api approveApi(Long id) {
//
//        Api api = apiRepository.findById(id)
//                .orElseThrow(() -> new RuntimeException("API not found"));
//
//          api.setStatus("APPROVED");
//
//          return apiRepository.save(api);
//    }
    
//
//           public Api rejectApi(Long id) {
//
//            Api api = apiRepository.findById(id)
//                         .orElseThrow(() -> new RuntimeException("API not found"));
//
//                  api.setStatus("REJECTED");
//
//                  return apiRepository.save(api);
//             }

    
}
