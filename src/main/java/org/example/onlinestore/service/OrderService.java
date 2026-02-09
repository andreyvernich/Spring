package org.example.onlinestore.service;

import lombok.AllArgsConstructor;
import org.example.onlinestore.entity.Customer;
import org.example.onlinestore.entity.Order;
import org.example.onlinestore.entity.Product;
import org.example.onlinestore.exception.CustomerNotFoundException;
import org.example.onlinestore.exception.InsufficientStockException;
import org.example.onlinestore.exception.OrderNotFoundException;
import org.example.onlinestore.exception.ProductNotFoundException;
import org.example.onlinestore.repository.CustomerRepository;
import org.example.onlinestore.repository.OrderRepository;
import org.example.onlinestore.repository.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@AllArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final CustomerRepository customerRepository;
    private final ProductRepository productRepository;

    @Transactional
    public Order createOrder(Order order) {
        Customer customer = customerRepository.findById(order.getCustomer().getId())
                .orElseThrow(() -> new CustomerNotFoundException("Customer not found with id: " + order.getCustomer().getId()));

        List<Product> products = order.getProducts().stream()
                .map(product -> productRepository.findById(product.getId())
                        .orElseThrow(() -> new ProductNotFoundException("Product not found with id: " + product.getId())))
                .collect(Collectors.toList());

        products.forEach(product -> {
            if (product.getQuantityInStock() <= 0) {
                throw new InsufficientStockException("Product '" + product.getName() + "' is out of stock");
            }
        });

        order.setCustomer(customer);
        order.setProducts(products);

        double totalPrice = products.stream()
                .mapToDouble(Product::getPrice)
                .sum();
        order.setTotalPrice(totalPrice);

        products.forEach(product -> {
            product.setQuantityInStock(product.getQuantityInStock() - 1);
            productRepository.save(product);
        });

        return orderRepository.save(order);
    }

    @Transactional(readOnly = true)
    public Order getOrderById(Long id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new OrderNotFoundException("Order not found with id: " + id));
    }
}
