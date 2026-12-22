
package com.apihub.core.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    // Handles role-based access errors
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<String> handleAccessDeniedException(
            AccessDeniedException ex) {

    	System.out.println(">>> ACCESS DENIED EXCEPTION HANDLER EXECUTED");
        System.out.println(">>> EXCEPTION: " + ex.getClass().getName());
        
        return ResponseEntity
                .status(HttpStatus.FORBIDDEN)
                .body("Access Denied");
    }

    // Handles other runtime exceptions
    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<String> handleRuntimeException(
            RuntimeException ex) {

    	   System.out.println(">>> RUNTIME EXCEPTION HANDLER EXECUTED");
    	    System.out.println(">>> EXCEPTION: " + ex.getClass().getName());
    	

        return ResponseEntity
                .status(HttpStatus.UNAUTHORIZED)
                .body(ex.getMessage());
    }
    
    
    @ExceptionHandler(ApiStatusException.class)
    public ResponseEntity<String> handleApiStatus(ApiStatusException ex) {

        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(ex.getMessage());
    }
    
    
    @ExceptionHandler(ApiNotFoundException.class)
    public ResponseEntity<String> handleApiNotFound(ApiNotFoundException ex) {

        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(ex.getMessage());
    }
    
    
    
}
