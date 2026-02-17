package com.example.demo.dto;

import java.time.LocalDateTime;


public record ErrorDetails(
 LocalDateTime timestamp,
 String message,
 String errorCode
) {}