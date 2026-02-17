package com.example.demo.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.example.demo.dto.ErrorDetails;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<Object> handleNotFound(ResourceNotFoundException ex) {
        return buildResponse(ex.getMessage(), HttpStatus.NOT_FOUND, null);
    }

    @ExceptionHandler(InsufficientStockException.class)
    public ResponseEntity<Object> handleStockError(InsufficientStockException ex) {

        return buildResponse("Opps! Stock nahi hai.", HttpStatus.BAD_REQUEST, ex.getMessage());
    }
    
 
        @ExceptionHandler(RuntimeException.class)
        public ResponseEntity<ErrorDetails> handleRuntimeException(RuntimeException ex) {
            ErrorDetails error = new ErrorDetails(
                LocalDateTime.now(),
                ex.getMessage(),
                "RESOURCE_NOT_FOUND"
            );
            return new ResponseEntity<>(error, HttpStatus.NOT_FOUND);
        }

        // Kisi bhi generic error ke liye (Jaise 500 error)
        @ExceptionHandler(Exception.class)
        public ResponseEntity<ErrorDetails> handleGlobalException(Exception ex) {
            ErrorDetails error = new ErrorDetails(
                LocalDateTime.now(),
                "An unexpected error occurred: " + ex.getMessage(),
                "INTERNAL_SERVER_ERROR"
            );
            return new ResponseEntity<>(error, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    
    
    
   @ExceptionHandler(OrderProcessingException.class)
    public ResponseEntity<Object> handleOrderError(OrderProcessingException ex) {
        return buildResponse("Order process nahi ho paya.", HttpStatus.INTERNAL_SERVER_ERROR, ex.getMessage());
    }

    @ExceptionHandler(UnauthorizedException.class)
    public ResponseEntity<Object> handleUnauthorized(UnauthorizedException ex) {
        return buildResponse("Aap authorized nahi hain.", HttpStatus.UNAUTHORIZED, ex.getMessage());
    }

    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<Object> handleIllegalStateException(IllegalStateException ex) {
        
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("timestamp", LocalDateTime.now());
        body.put("status", HttpStatus.BAD_REQUEST.value());
        body.put("error", "Bad Request");
        body.put("message", ex.getMessage());

        return new ResponseEntity<>(body, HttpStatus.BAD_REQUEST);
    }
    
    private ResponseEntity<Object> buildResponse(String message, HttpStatus status, String details) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("timestamp", LocalDateTime.now());
        body.put("status", status.value());
        body.put("message", message);
        
        if (details != null) {
            body.put("details", details);
        }
        
        return new ResponseEntity<>(body, status);
    }
}



 
