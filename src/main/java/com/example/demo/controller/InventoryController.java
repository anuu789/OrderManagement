package com.example.demo.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import com.example.demo.service.Impl.InventoryService;

import java.util.UUID;

@RestController
@RequestMapping("/api/inventory")
@RequiredArgsConstructor
public class InventoryController {

    private final InventoryService inventoryService;

    
    @PutMapping("/{productId}/update")
    public String updateStock(@PathVariable UUID productId, @RequestParam Integer quantity) {
        inventoryService.updateStock(productId, -quantity); 
        return "Stock updated successfully!";
    }
}