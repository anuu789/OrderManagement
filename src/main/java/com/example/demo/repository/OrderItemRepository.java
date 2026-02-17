package com.example.demo.repository;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.demo.entity.OrderItem;
@Repository
public interface OrderItemRepository extends JpaRepository<OrderItem, UUID>{

}
