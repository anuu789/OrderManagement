package com.example.demo.controller;



import com.example.demo.dto.OrderResponseDTO;
import com.example.demo.service.Impl.OrderService;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @PostMapping("/{userId}/checkout")
    public ResponseEntity<OrderResponseDTO> placeOrder(@PathVariable UUID userId) {
        return ResponseEntity.ok(orderService.placeOrder(userId));
    }
    
    @GetMapping("/history/{userId}")
    public ResponseEntity<List<OrderResponseDTO>> getOrderHistory(@PathVariable UUID userId) {
        List<OrderResponseDTO> history = orderService.getUserOrderHistory(userId);
        return ResponseEntity.ok(history);
    }
}