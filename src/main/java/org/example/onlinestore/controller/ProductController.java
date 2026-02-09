package org.example.onlinestore.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import lombok.AllArgsConstructor;
import org.example.onlinestore.entity.DeleteResponse;
import org.example.onlinestore.entity.Product;
import org.example.onlinestore.exception.JsonProcessingException;
import org.example.onlinestore.exception.ValidationException;
import org.example.onlinestore.service.ProductService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@AllArgsConstructor
@RestController
@RequestMapping("/api/products")
public class ProductController {

    private final ProductService productService;
    private final ObjectMapper objectMapper;
    private final Validator validator;

    @GetMapping
    public ResponseEntity<String> getAllProducts() {
        try {
            List<Product> products = productService.getAllProducts();
            String json = objectMapper.writeValueAsString(products);
            return ResponseEntity.ok(json);
        } catch (com.fasterxml.jackson.core.JsonProcessingException e) {
            throw new JsonProcessingException("Error convert products to JSON", e);
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<String> getProductById(@PathVariable Long id) {
        try {
            Product product = productService.getProductById(id);
            String json = objectMapper.writeValueAsString(product);
            return ResponseEntity.ok(json);
        } catch (com.fasterxml.jackson.core.JsonProcessingException e) {
            throw new JsonProcessingException("Error converting product to JSON", e);
        }
    }

    @PostMapping
    public ResponseEntity<String> createProduct(@RequestBody String productJson) {
        try {
            Product product = objectMapper.readValue(productJson, Product.class);
            validateProduct(product);
            Product createdProduct = productService.createProduct(product);
            String responseJson = objectMapper.writeValueAsString(createdProduct);
            return ResponseEntity.status(HttpStatus.CREATED).body(responseJson);

        } catch (com.fasterxml.jackson.core.JsonProcessingException e) {
            throw new JsonProcessingException("Invalid JSON format: " + e.getMessage(), e);
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<String> updateProduct(@PathVariable Long id, @RequestBody String productJson) {
        try {
            Product productDetails = objectMapper.readValue(productJson, Product.class);
            validateProduct(productDetails);
            Product updatedProduct = productService.updateProduct(id, productDetails);
            String responseJson = objectMapper.writeValueAsString(updatedProduct);
            return ResponseEntity.ok(responseJson);

        } catch (com.fasterxml.jackson.core.JsonProcessingException e) {
            throw new JsonProcessingException("Invalid JSON format: " + e.getMessage(), e);
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteProduct(@PathVariable Long id) {
        productService.deleteProduct(id);

        try {
            String responseJson = objectMapper.writeValueAsString(
                    new DeleteResponse("Product deleted successfully")
            );
            return ResponseEntity.ok(responseJson);
        } catch (com.fasterxml.jackson.core.JsonProcessingException e) {
            throw new JsonProcessingException("Error creating response", e);
        }
    }

    private void validateProduct(Product product) {
        Set<ConstraintViolation<Product>> violations = validator.validate(product);
        if (!violations.isEmpty()) {
            String errors = violations.stream()
                    .map(v -> v.getPropertyPath() + ": " + v.getMessage())
                    .collect(Collectors.joining(", "));
            throw new ValidationException("Product validation failed: " + errors);
        }
    }
}
