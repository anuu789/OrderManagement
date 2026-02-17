package com.example.demo.service;

import com.example.demo.dto.CartItemDTO;
import com.example.demo.dto.OrderResponseDTO;
import com.example.demo.entity.Order;
import com.example.demo.entity.OrderItem;
import com.example.demo.exception.InsufficientStockException;
import com.example.demo.exception.ResourceNotFoundException;
import com.example.demo.repository.CartRepository;
import com.example.demo.repository.OrderRepository;
import com.example.demo.service.Impl.InventoryService;
import com.example.demo.service.Impl.OrderService;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

    private final CartRepository cartRepository;
    private final OrderRepository orderRepository;
    private final InventoryService inventoryService;

   
    @Value("${app.discount.threshold:1000}")
    private double threshold;

    @Value("${app.discount.percentage:10}")
    private double discountPercent;

    @Override
    @Transactional
    public OrderResponseDTO placeOrder(UUID userId) {
      
        var cart = cartRepository.findByUserIdAndIsOrderedFalse(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Empty cart cannot be ordered"));

        
        cart.getItems().forEach(item -> 
            inventoryService.updateStock(item.getProduct().getId(), item.getQuantity())
        );

      
        double subTotal = cart.getItems().stream()
                .mapToDouble(i -> i.getProduct().getPrice() * i.getQuantity()).sum();

        
        double discountAmount = 0;
        if (subTotal >= threshold) {
            discountAmount = subTotal * (discountPercent / 100);
        }
        double finalAmount = subTotal - discountAmount;

       
        Order order = Order.builder()
                .user(cart.getUser())
                .status("CONFIRMED")
                .totalAmount(finalAmount) 
                .build();

        
        var orderItems = cart.getItems().stream().map(cartItem -> 
            OrderItem.builder()
                .order(order)
                .product(cartItem.getProduct())
                .quantity(cartItem.getQuantity())
                .priceAtOrder(cartItem.getProduct().getPrice())
                .build()
        ).collect(Collectors.toList());

        order.setOrderItems(orderItems);
        
      
        cart.setOrdered(true);
        cartRepository.save(cart);
        Order savedOrder = orderRepository.save(order);

       
        return mapToOrderDTO(savedOrder, subTotal, discountAmount, finalAmount);
    }

    
  
    
    @Override
    public List<OrderResponseDTO> getUserOrderHistory(UUID userId) {
        List<Order> orders = orderRepository.findByUserIdOrderByCreatedAtDesc(userId);
        
        return orders.stream()
                .map(order -> {
                    
                    double subTotal = order.getOrderItems().stream()
                            .mapToDouble(i -> i.getPriceAtOrder() * i.getQuantity()).sum();
                    
                    
                    double finalAmount = order.getTotalAmount();
                    double discount = subTotal - finalAmount;

                    
                    return mapToOrderDTO(order, subTotal, discount, finalAmount);
                })
                .collect(Collectors.toList());
    }
    private OrderResponseDTO mapToOrderDTO(Order order, double subTotal, double discountAmount, double finalAmount) {
        var items = order.getOrderItems().stream()
                .map(i -> new CartItemDTO(i.getProduct().getId(), i.getProduct().getName(), 
                     i.getQuantity(), i.getPriceAtOrder(), i.getQuantity() * i.getPriceAtOrder()))
                .collect(Collectors.toList());

        String message = (discountAmount > 0) ? String.format("%.0f%% Discount Applied!", discountPercent) : "No discount applied";

        return new OrderResponseDTO(
                order.getId(),
                LocalDateTime.now(), 
                order.getStatus(),   
                subTotal,            
                discountAmount,      
                finalAmount,         
                message,             
                items               
        );
        
        
        
    }
}