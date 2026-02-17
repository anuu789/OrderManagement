package com.example.demo.dto;

import java.util.UUID;
import java.util.List;
import java.time.LocalDateTime;

public record OrderResponseDTO(
    UUID orderId,
    LocalDateTime orderDate,
    String status,
    Double subTotal,      
    Double discount,     
    Double finalPayable,  
    String message,       
    List<CartItemDTO> items 
) {}