package com.example.demo.service.Impl;

import com.example.demo.dto.ProductDTO;
import java.util.List;
import java.util.UUID;

public interface ProductService {
    ProductDTO createProduct(ProductDTO dto);
    ProductDTO getProductById(UUID id);
    List<ProductDTO> getAllProducts();
    void deleteProduct(UUID id);
}