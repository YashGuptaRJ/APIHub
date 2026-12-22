
package com.apihub.core.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class TestController {

    @GetMapping("/api/test/protected")
    public ResponseEntity<String> protectedApi() {
        return ResponseEntity.ok("JWT Authentication Successful!");
    }
}
