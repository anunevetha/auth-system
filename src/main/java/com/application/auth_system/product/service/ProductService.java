package com.application.auth_system.product.service;

import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.application.auth_system.product.dto.ProductRequest;
import com.application.auth_system.product.dto.ProductResponse;
import com.application.auth_system.product.entity.Product;
import com.application.auth_system.product.repository.ProductRepository;

@Service
@Transactional
public class ProductService {

    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    // CREATE
    public ProductResponse createProduct(ProductRequest request) {

        Product product = new Product(
            request.name().trim(),
            request.description(),
            request.price(),
            request.quantity()
        );

        Product savedProduct = productRepository.save(product);

        return ProductResponse.from(savedProduct);
    }

    // GET BY ID
    @Transactional(readOnly = true)
    public ProductResponse getProductById(UUID id) {

        Product product = findProduct(id);

        return ProductResponse.from(product);
    }

    // GET ALL WITH PAGINATION
    @Transactional(readOnly = true)
    public Page<ProductResponse> getAllProducts(Pageable pageable) {

        return productRepository.findAll(pageable)
                .map(ProductResponse::from);
    }

    // UPDATE
    public ProductResponse updateProduct(
            UUID id, ProductRequest request) {

        Product product = findProduct(id);

        product.setName(request.name().trim());
        product.setDescription(request.description());
        product.setPrice(request.price());
        product.setQuantity(request.quantity());

        Product updatedProduct = productRepository.save(product);

        return ProductResponse.from(updatedProduct);
    }

    // DELETE
    public void deleteProduct(UUID id) {

        Product product = findProduct(id);

        productRepository.delete(product);
    }

    // COMMON LOOKUP
    private Product findProduct(UUID id) {

        return productRepository.findById(id)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Product not found with ID: " + id
            ));
    }
}
