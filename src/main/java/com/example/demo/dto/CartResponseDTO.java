package com.example.demo.dto;


import java.util.UUID;
import java.util.List;

public record CartResponseDTO(
    UUID cartId,
    List<CartItemDTO> items,
    Double totalAmount
) {}