package org.example.shop.entity;
import com.fasterxml.jackson.annotation.JsonView;
import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "orders")
public class Order {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @JsonView({Views.OrderSummary.class, Views.OrderDetails.class, Views.UserDetails.class})
    private Long id;

    @NotNull(message = "Total amount must be not null")
    @DecimalMin(value = "0.0", inclusive = false, message = "Total amount must be greater than 0")
    @JsonView({Views.OrderSummary.class, Views.OrderDetails.class, Views.UserDetails.class})
    private BigDecimal totalAmount;

    @NotBlank(message = "Status must be not null")
    @JsonView({Views.OrderSummary.class, Views.OrderDetails.class, Views.UserDetails.class})
    private String status;

    @JsonView({Views.OrderSummary.class, Views.OrderDetails.class, Views.UserDetails.class})
    private LocalDateTime orderDate;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    @JsonView(Views.OrderDetails.class)
    private User user;

    @PrePersist
    protected void onCreate() {
        if (orderDate == null) {
            orderDate = LocalDateTime.now();
        }
    }
}
