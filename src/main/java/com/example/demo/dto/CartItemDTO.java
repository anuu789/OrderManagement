package com.example.demo.dto;


import java.util.UUID;

public record CartItemDTO(
    UUID productId,
    String productName,
    Integer quantity,
    Double unitPrice,
    Double subTotal
) {}
