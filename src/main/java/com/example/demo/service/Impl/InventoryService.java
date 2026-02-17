package com.example.demo.service.Impl;



import java.util.UUID;

public interface InventoryService {
    void updateStock(UUID productId, Integer quantity);
    boolean checkStock(UUID productId, Integer quantity);
}
