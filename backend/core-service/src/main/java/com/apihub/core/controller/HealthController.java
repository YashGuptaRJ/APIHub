package com.apihub.core.controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HealthController {
	
	 @GetMapping("/api/health")
	    public String checkHealth() {
	        return "APIHub Core Service is Running!";
	    };

}
