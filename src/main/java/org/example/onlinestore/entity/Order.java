package org.example.onlinestore.entity;

import com.fasterxml.jackson.annotation.*;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "orders")
@Data
public class Order {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @JsonProperty("orderId")
    private Long id;

    @ManyToOne
    @JoinColumn(name = "customer_id", nullable = false)
    @NotNull(message = "Customer is required")
    @JsonProperty("customer")
    private Customer customer;

    @ManyToMany
    @JoinTable(
            name = "order_products",
            joinColumns = @JoinColumn(name = "order_id"),
            inverseJoinColumns = @JoinColumn(name = "product_id")
    )
    @NotEmpty(message = "Order must contain at least one product")
    @JsonProperty("products")
    private List<Product> products;

    @JsonProperty("orderDate")
    private LocalDateTime orderDate;

    @NotBlank(message = "Shipping address is required")
    @Size(min = 10, max = 200, message = "Shipping address must be between 10 and 200 characters")
    @JsonProperty("shippingAddress")
    private String shippingAddress;

    @NotNull(message = "Total price is required")
    @Positive(message = "Total price must be positive")
    @JsonProperty("totalPrice")
    private Double totalPrice;

    @Enumerated(EnumType.STRING)
    @JsonProperty("orderStatus")
    private OrderStatus orderStatus;

    @PrePersist
    protected void onCreate() {
        orderDate = LocalDateTime.now();
        if (orderStatus == null) {
            orderStatus = OrderStatus.PENDING;
        }
    }
}
