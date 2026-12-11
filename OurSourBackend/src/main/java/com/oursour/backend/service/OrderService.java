package com.oursour.backend.service;

import com.oursour.backend.dto.OrderItemRequest;
import com.oursour.backend.dto.OrderRequest;
import com.oursour.backend.model.Order;
import com.oursour.backend.model.OrderItem;
import com.oursour.backend.model.Product;
import com.oursour.backend.model.User;
import com.oursour.backend.repository.OrderRepository;
import com.oursour.backend.repository.ProductRepository;
import com.oursour.backend.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class OrderService {

    public static final double FREE_SHIPPING_THRESHOLD = 50000.0;
    public static final double STANDARD_SHIPPING_COST = 3990.0;

    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;

    public OrderService(OrderRepository orderRepository, ProductRepository productRepository, UserRepository userRepository) {
        this.orderRepository = orderRepository;
        this.productRepository = productRepository;
        this.userRepository = userRepository;
    }

    public List<Order> findAll() {
        return orderRepository.findAllByOrderByOrderDateDesc();
    }

    public List<Order> findByUserId(Long userId) {
        return orderRepository.findByUserIdOrderByOrderDateDesc(userId);
    }

    public List<Order> findByEmail(String email) {
        return userRepository.findByEmail(email)
                .map(u -> orderRepository.findByUserIdOrderByOrderDateDesc(u.getId()))
                .orElse(List.of());
    }

    public Optional<Order> findById(Long id) {
        return orderRepository.findById(id);
    }

    @Transactional
    public Order createOrder(OrderRequest request, String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado: " + email));

        double subtotal = 0.0;
        Order order = new Order();
        order.setUser(user);
        order.setShippingAddress(request.getShippingAddress());
        order.setCity(request.getCity());
        order.setPaymentMethod(request.getPaymentMethod());
        order.setStatus("PAID");

        for (OrderItemRequest itemReq : request.getItems()) {
            Product product = productRepository.findById(itemReq.getProductId())
                    .orElseThrow(() -> new IllegalArgumentException("Producto no encontrado con ID: " + itemReq.getProductId()));

            if (product.getStock() < itemReq.getQuantity()) {
                throw new IllegalStateException("Stock insuficiente para el producto: " + product.getName());
            }

            product.setStock(product.getStock() - itemReq.getQuantity());
            productRepository.save(product);

            double itemTotal = product.getPrice() * itemReq.getQuantity();
            subtotal += itemTotal;

            OrderItem orderItem = new OrderItem(product, itemReq.getQuantity(), product.getPrice());
            order.addItem(orderItem);
        }

        double shipping = (subtotal >= FREE_SHIPPING_THRESHOLD) ? 0.0 : STANDARD_SHIPPING_COST;
        order.setSubtotal(subtotal);
        order.setShippingCost(shipping);
        order.setTotal(subtotal + shipping);

        return orderRepository.save(order);
    }
}
