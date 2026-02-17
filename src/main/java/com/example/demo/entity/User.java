package com.example.demo.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Entity
@Table(name = "users")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor


public class User extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    
    @Column(name = "id", columnDefinition = "BINARY(16)", updatable = false, nullable = false)
    private UUID id;
  

    @Column(unique = true, nullable = false)
    private String email;

    private String password;
    private String fullName;
    private String role; 
}