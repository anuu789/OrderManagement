package com.example.demo.dto;

import java.time.LocalDateTime;
import java.util.UUID;

public record InvoiceResponseDTO(
		UUID id,
    String invoiceNumber,
    UUID orderId,
    Double totalAmount,
    String documentType, 
    String status,      
    String customerName,
    LocalDateTime generatedAt
 
) {}