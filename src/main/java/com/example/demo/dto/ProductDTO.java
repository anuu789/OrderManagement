package com.example.demo.dto;
import java.util.UUID;

public record ProductDTO(
    UUID id,
    String name,
    String description,
    Double price,
    Integer stockQuantity 
) {}