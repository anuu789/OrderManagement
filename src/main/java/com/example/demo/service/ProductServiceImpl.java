package com.example.demo.service;

import com.example.demo.dto.ProductDTO;
import com.example.demo.entity.Inventory;
import com.example.demo.entity.Product;
import com.example.demo.exception.ResourceNotFoundException;
import com.example.demo.repository.InventoryRepository;
import com.example.demo.repository.ProductRepository;
import com.example.demo.service.Impl.ProductService;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;
    private final InventoryRepository inventoryRepository;

    @Override
    @Transactional
    public ProductDTO createProduct(ProductDTO dto) {
        
        Product product = Product.builder()
                .name(dto.name())
                .description(dto.description())
                .price(dto.price())
                .build();
        
        Product savedProduct = productRepository.save(product);

       
        Inventory inventory = Inventory.builder()
                .product(savedProduct)
                .quantity(dto.stockQuantity() != null ? dto.stockQuantity() : 0)
                .build();
        
        inventoryRepository.save(inventory);

        return new ProductDTO(
                savedProduct.getId(),
                savedProduct.getName(),
                savedProduct.getDescription(),
                savedProduct.getPrice(),
                inventory.getQuantity()
        );
    }

    @Override
    public ProductDTO getProductById(UUID id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + id));

        
        Integer stock = inventoryRepository.findByProductId(id)
                .map(Inventory::getQuantity)
                .orElse(0);

        return new ProductDTO(
                product.getId(),
                product.getName(),
                product.getDescription(),
                product.getPrice(),
                stock
        );
    }

    @Override
    public List<ProductDTO> getAllProducts() {
        return productRepository.findAll().stream()
                .map(product -> {
                    Integer stock = inventoryRepository.findByProductId(product.getId())
                            .map(Inventory::getQuantity)
                            .orElse(0);
                    return new ProductDTO(
                            product.getId(),
                            product.getName(),
                            product.getDescription(),
                            product.getPrice(),
                            stock
                    );
                }).collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void deleteProduct(UUID id) {
        if (!productRepository.existsById(id)) {
            throw new ResourceNotFoundException("Product not found");
        }
       
        productRepository.deleteById(id);
        	throw new ResourceNotFoundException("Product is delete");
        	        
        	}
    
}