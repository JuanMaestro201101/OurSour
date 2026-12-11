package com.oursour.backend.controller;

import com.oursour.backend.dto.OrderRequest;
import com.oursour.backend.model.Order;
import com.oursour.backend.service.OrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
@Tag(name = "Pedidos y Carro", description = "Procesamiento de compras, despacho y cálculo de totales (requiere JWT)")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @GetMapping
    @Operation(summary = "Listar todos los pedidos (solo ADMIN)")
    public ResponseEntity<List<Order>> getAllOrders() {
        return ResponseEntity.ok(orderService.findAll());
    }

    @GetMapping("/me")
    @Operation(summary = "Listar los pedidos del usuario del token")
    public ResponseEntity<List<Order>> getMyOrders(Authentication auth) {
        return ResponseEntity.ok(orderService.findByEmail(auth.getName()));
    }

    @GetMapping("/user/{userId}")
    @Operation(summary = "Listar pedidos por ID de usuario (solo ADMIN)")
    public ResponseEntity<List<Order>> getOrdersByUserId(@PathVariable Long userId) {
        return ResponseEntity.ok(orderService.findByUserId(userId));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener detalle de un pedido")
    public ResponseEntity<Order> getOrderById(@PathVariable Long id, Authentication auth) {
        boolean esAdmin = auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
        return orderService.findById(id)
                .filter(o -> esAdmin || o.getUser().getEmail().equals(auth.getName()))
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    @Operation(summary = "Crear pedido (Checkout Sandbox) para el usuario del token")
    public ResponseEntity<Order> createOrder(@Valid @RequestBody OrderRequest request, Authentication auth) {
        return ResponseEntity.ok(orderService.createOrder(request, auth.getName()));
    }
}
