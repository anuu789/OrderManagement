package com.example.demo.service;

import com.example.demo.dto.CartItemDTO;
import com.example.demo.dto.CartResponseDTO;
import com.example.demo.entity.Cart;
import com.example.demo.entity.CartItem;
import com.example.demo.entity.Product;
import com.example.demo.exception.ResourceNotFoundException;
import com.example.demo.repository.*;
import com.example.demo.service.Impl.CartService;
import com.example.demo.service.Impl.InventoryService;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CartServiceImpl implements CartService {

    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;
    private final InventoryService inventoryService;

    @Override
    @Transactional
    public CartResponseDTO addItemToCart(UUID userId, UUID productId, Integer quantity) {
       
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with ID: " + productId));
        
        inventoryService.checkStock(productId, quantity);

        
        Cart cart = cartRepository.findByUserIdAndIsOrderedFalse(userId)
                .orElseGet(() -> {
                    var user = userRepository.findById(userId)
                            .orElseThrow(() -> new ResourceNotFoundException("User not found with ID: " + userId));
                    return cartRepository.save(Cart.builder()
                            .user(user)
                            .isOrdered(false)
                            .build());
                });

        
        boolean alreadyInCart = cart.getItems().stream()
                .anyMatch(item -> item.getProduct().getId().equals(productId));

        if (alreadyInCart) {
            // Bhai, agar pehle se hai toh error fenk do
            throw new IllegalStateException("Bhai, ye item cart mein pehle se hai! Wahan se hi order process kijiye.");
        }

       
        CartItem newItem = CartItem.builder()
                .cart(cart)
                .product(product)
                .quantity(quantity)
                .build();
        
        cart.getItems().add(newItem);

        
        Cart savedCart = cartRepository.save(cart);
        return mapToDTO(savedCart);
    }

    @Override
    @Transactional(readOnly = true)
    public CartResponseDTO getCartByUser(UUID userId) {
        Cart cart = cartRepository.findByUserIdAndIsOrderedFalse(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Active cart not found for user: " + userId));
        return mapToDTO(cart);
    }

    @Override
    @Transactional
    public void clearCart(UUID userId) {
        Cart cart = cartRepository.findByUserIdAndIsOrderedFalse(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Cart not found"));
        
        
        cartItemRepository.deleteAll(cart.getItems());
        cart.getItems().clear();
        cartRepository.save(cart);
    }

    
    private CartResponseDTO mapToDTO(Cart cart) {
        var items = cart.getItems().stream()
                .map(item -> new CartItemDTO(
                        item.getProduct().getId(),
                        item.getProduct().getName(),
                        item.getQuantity(),
                        item.getProduct().getPrice(),
                        item.getQuantity() * item.getProduct().getPrice()
                )).collect(Collectors.toList());

        double total = items.stream().mapToDouble(CartItemDTO::subTotal).sum();
        
        return new CartResponseDTO(cart.getId(), items, total);
    }
}