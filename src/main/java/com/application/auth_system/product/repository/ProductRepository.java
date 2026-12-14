package com.application.auth_system.product.repository;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.application.auth_system.product.entity.Product;

public interface ProductRepository extends JpaRepository<Product, UUID> {

}
