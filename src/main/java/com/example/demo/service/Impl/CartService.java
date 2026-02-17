package com.example.demo.service.Impl;

import com.example.demo.dto.CartResponseDTO;
import java.util.UUID;

public interface CartService {
    CartResponseDTO addItemToCart(UUID userId, UUID productId, Integer quantity);
    CartResponseDTO getCartByUser(UUID userId);
    void clearCart(UUID userId);
}