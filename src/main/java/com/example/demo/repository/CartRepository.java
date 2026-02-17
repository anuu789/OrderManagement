package com.example.demo.repository;



import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.example.demo.entity.Cart;
@Repository
public interface CartRepository  extends JpaRepository<Cart, UUID>{
	@Query("SELECT c FROM Cart c LEFT JOIN FETCH c.items WHERE c.user.id = :userId AND c.isOrdered = false")
    Optional<Cart> findByUserIdAndIsOrderedFalse(@Param("userId") UUID userId);
}
