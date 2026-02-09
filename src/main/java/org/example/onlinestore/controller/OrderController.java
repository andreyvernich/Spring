package org.example.onlinestore.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import lombok.AllArgsConstructor;
import org.example.onlinestore.entity.Order;
import org.example.onlinestore.exception.JsonProcessingException;
import org.example.onlinestore.exception.ValidationException;
import org.example.onlinestore.service.OrderService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Set;
import java.util.stream.Collectors;

@AllArgsConstructor
@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService orderService;
    private final ObjectMapper objectMapper;
    private final Validator validator;

    @PostMapping
    public ResponseEntity<String> createOrder(@RequestBody String orderJson) {
        try {
            Order order = objectMapper.readValue(orderJson, Order.class);
            validateOrder(order);
            Order createdOrder = orderService.createOrder(order);
            String responseJson = objectMapper.writeValueAsString(createdOrder);
            return ResponseEntity.status(HttpStatus.CREATED).body(responseJson);

        } catch (com.fasterxml.jackson.core.JsonProcessingException e) {
            throw new JsonProcessingException("Invalid JSON format: " + e.getMessage(), e);
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<String> getOrderById(@PathVariable Long id) {
        try {
            Order order = orderService.getOrderById(id);
            String json = objectMapper.writeValueAsString(order);
            return ResponseEntity.ok(json);
        } catch (com.fasterxml.jackson.core.JsonProcessingException e) {
            throw new JsonProcessingException("Error converting order to JSON", e);
        }
    }

    private void validateOrder(Order order) {
        Set<ConstraintViolation<Order>> violations = validator.validate(order);
        if (!violations.isEmpty()) {
            String errors = violations.stream()
                    .map(v -> v.getPropertyPath() + ": " + v.getMessage())
                    .collect(Collectors.joining(", "));
            throw new ValidationException("Order validation failed: " + errors);
        }
        String anjkj = "hjkj";
    }

}
