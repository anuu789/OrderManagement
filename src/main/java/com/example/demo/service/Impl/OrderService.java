package com.example.demo.service.Impl;

import com.example.demo.dto.OrderResponseDTO;

import java.util.List;
import java.util.UUID;

public interface OrderService {
    OrderResponseDTO placeOrder(UUID userId);
    List<OrderResponseDTO> getUserOrderHistory(UUID userId);
}