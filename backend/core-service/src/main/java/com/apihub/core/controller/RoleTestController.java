
package com.apihub.core.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class RoleTestController {

    @GetMapping("/api/test/user")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<String> userAccess() {
        return ResponseEntity.ok("Welcome USER! Access Granted.");
    }

    @GetMapping("/api/test/provider")
    @PreAuthorize("hasRole('API_PROVIDER')")
    public ResponseEntity<String> providerAccess() {
        return ResponseEntity.ok("Welcome API PROVIDER! Access Granted.");
    }

    @GetMapping("/api/test/admin")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<String> adminAccess() {
        return ResponseEntity.ok("Welcome ADMIN! Access Granted.");
    }
}

