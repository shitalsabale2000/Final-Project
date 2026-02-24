package com.eagritrade.controller;

import com.eagritrade.dto.CreateOrderDto;
import com.eagritrade.dto.OrderDto;
import com.eagritrade.dto.UpdateOrderStatusDto;
import com.eagritrade.model.Order;
import com.eagritrade.model.Product;
import com.eagritrade.model.User;
import com.eagritrade.repository.OrderRepository;
import com.eagritrade.repository.ProductRepository;
import com.eagritrade.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/Orders")
@CrossOrigin(origins = {"http://localhost:3000", "http://localhost:3001", "http://localhost:5173"})
public class OrderController {

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private UserRepository userRepository;

    // GET: api/Orders/buyer/my-orders
    @GetMapping("/buyer/my-orders")
    public ResponseEntity<?> getBuyerOrders() {
        try {
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            if (auth == null || !auth.isAuthenticated()) {
                return ResponseEntity.status(401).body(Map.of("message", "Unauthorized"));
            }

            Long userId = Long.parseLong(auth.getName());
            User user = userRepository.findById(userId).orElse(null);
            
            if (user == null || !"Buyer".equals(user.getRole())) {
                return ResponseEntity.status(403).body(Map.of("message", "Only buyers can access this endpoint"));
            }

            List<Order> orders = orderRepository.findByBuyer_UserId(userId);
            List<OrderDto> orderDtos = orders.stream().map(this::convertToOrderDto).collect(Collectors.toList());

            return ResponseEntity.ok(orderDtos);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body(Map.of("message", "Internal server error: " + e.getMessage()));
        }
    }

    // GET: api/Orders/farmer/my-orders
    @GetMapping("/farmer/my-orders")
    public ResponseEntity<?> getFarmerOrders() {
        try {
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            if (auth == null || !auth.isAuthenticated()) {
                return ResponseEntity.status(401).body(Map.of("message", "Unauthorized"));
            }

            Long userId = Long.parseLong(auth.getName());
            User user = userRepository.findById(userId).orElse(null);
            
            if (user == null || !"Farmer".equals(user.getRole())) {
                return ResponseEntity.status(403).body(Map.of("message", "Only farmers can access this endpoint"));
            }

            List<Order> orders = orderRepository.findByProduct_Farmer_UserId(userId);
            List<OrderDto> orderDtos = orders.stream().map(this::convertToOrderDto).collect(Collectors.toList());

            return ResponseEntity.ok(orderDtos);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body(Map.of("message", "Internal server error: " + e.getMessage()));
        }
    }

    // GET: api/Orders/my-orders
    @GetMapping("/my-orders")
    public ResponseEntity<?> getMyOrders() {
        try {
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            if (auth == null || !auth.isAuthenticated()) {
                return ResponseEntity.status(401).body(Map.of("message", "Unauthorized"));
            }

            Long userId = Long.parseLong(auth.getName());
            User user = userRepository.findById(userId).orElse(null);
            
            if (user == null) {
                return ResponseEntity.status(404).body(Map.of("message", "User not found"));
            }

            List<Order> orders;
            if ("Buyer".equals(user.getRole())) {
                orders = orderRepository.findByBuyer_UserId(userId);
            } else if ("Farmer".equals(user.getRole())) {
                orders = orderRepository.findByProduct_Farmer_UserId(userId);
            } else {
                return ResponseEntity.ok(List.of());
            }

            List<OrderDto> orderDtos = orders.stream().map(this::convertToOrderDto).collect(Collectors.toList());

            return ResponseEntity.ok(orderDtos);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body(Map.of("message", "Internal server error: " + e.getMessage()));
        }
    }

    // GET: api/Orders/5
    @GetMapping("/{id}")
    public ResponseEntity<?> getOrder(@PathVariable Long id) {
        try {
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            if (auth == null || !auth.isAuthenticated()) {
                return ResponseEntity.status(401).body(Map.of("message", "Unauthorized"));
            }

            Long userId = Long.parseLong(auth.getName());
            User user = userRepository.findById(userId).orElse(null);
            
            if (user == null) {
                return ResponseEntity.status(404).body(Map.of("message", "User not found"));
            }

            Order order = orderRepository.findById(id).orElse(null);
            if (order == null) {
                return ResponseEntity.status(404).body(Map.of("message", "Order not found"));
            }

            // Check authorization
            boolean isAuthorized = false;
            if ("Buyer".equals(user.getRole()) && order.getBuyer().getUserId().equals(userId)) {
                isAuthorized = true;
            } else if ("Farmer".equals(user.getRole()) && order.getProduct().getFarmer().getUserId().equals(userId)) {
                isAuthorized = true;
            } else if ("Admin".equals(user.getRole())) {
                isAuthorized = true;
            }

            if (!isAuthorized) {
                return ResponseEntity.status(403).body(Map.of("message", "You don't have permission to view this order"));
            }

            OrderDto orderDto = convertToOrderDto(order);
            return ResponseEntity.ok(orderDto);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body(Map.of("message", "Internal server error: " + e.getMessage()));
        }
    }

    // POST: api/Orders
    @PostMapping
    public ResponseEntity<?> createOrder(@RequestBody CreateOrderDto dto) {
        try {
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            if (auth == null || !auth.isAuthenticated()) {
                return ResponseEntity.status(401).body(Map.of("message", "Unauthorized"));
            }

            Long userId = Long.parseLong(auth.getName());
            User buyer = userRepository.findById(userId).orElse(null);
            
            if (buyer == null || !"Buyer".equals(buyer.getRole())) {
                return ResponseEntity.status(403).body(Map.of("message", "Only buyers can create orders"));
            }

            Product product = productRepository.findById(dto.getProductId()).orElse(null);
            if (product == null) {
                return ResponseEntity.status(404).body(Map.of("message", "Product not found"));
            }

            if (!product.isAvailable()) {
                return ResponseEntity.status(400).body(Map.of("message", "Product is not available"));
            }

            if (product.getQuantity() < dto.getQuantity()) {
                return ResponseEntity.status(400).body(Map.of("message", "Insufficient product quantity"));
            }

            Order order = new Order();
            order.setProduct(product);
            order.setBuyer(buyer);
            order.setQuantity(dto.getQuantity());
            order.setTotalAmount(product.getPrice().multiply(java.math.BigDecimal.valueOf(dto.getQuantity())));
            order.setShippingAddress(dto.getShippingAddress());
            order.setStatus("Pending");
            order.setPaymentStatus("Pending");
            order.setOrderDate(LocalDateTime.now());
            order.setUpdatedAt(LocalDateTime.now());

            if (dto.getBidId() != null) {
                // Note: In the .NET version bidId is set, but in our model we have a relationship
                // We'll need to add a bidId field to Order model or handle this differently
                // For now, we'll skip setting it as the relationship is more important
            }

            // Update product quantity
            product.setQuantity(product.getQuantity() - dto.getQuantity());
            if (product.getQuantity() == 0) {
                product.setAvailable(false);
            }
            productRepository.save(product);

            Order savedOrder = orderRepository.save(order);
            OrderDto orderDto = convertToOrderDto(savedOrder);

            return ResponseEntity.ok(orderDto);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body(Map.of("message", "Internal server error: " + e.getMessage()));
        }
    }

    // PUT: api/Orders/5/status
    @PutMapping("/{id}/status")
    public ResponseEntity<?> updateOrderStatus(@PathVariable Long id, @RequestBody UpdateOrderStatusDto dto) {
        try {
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            if (auth == null || !auth.isAuthenticated()) {
                return ResponseEntity.status(401).body(Map.of("message", "Unauthorized"));
            }

            Long userId = Long.parseLong(auth.getName());
            User user = userRepository.findById(userId).orElse(null);
            
            if (user == null) {
                return ResponseEntity.status(404).body(Map.of("message", "User not found"));
            }

            Order order = orderRepository.findById(id).orElse(null);
            if (order == null) {
                return ResponseEntity.status(404).body(Map.of("message", "Order not found"));
            }

            // Check authorization - only farmers and admins can update order status
            boolean isAuthorized = false;
            if ("Farmer".equals(user.getRole()) && order.getProduct().getFarmer().getUserId().equals(userId)) {
                isAuthorized = true;
            } else if ("Admin".equals(user.getRole())) {
                isAuthorized = true;
            }

            if (!isAuthorized) {
                return ResponseEntity.status(403).body(Map.of("message", "You don't have permission to update this order"));
            }

            if (dto.getStatus() != null) {
                order.setStatus(dto.getStatus());
            }
            if (dto.getPaymentStatus() != null) {
                order.setPaymentStatus(dto.getPaymentStatus());
            }
            if (dto.getTransactionId() != null) {
                order.setTransactionId(dto.getTransactionId());
            }

            order.setUpdatedAt(LocalDateTime.now());

            if ("Delivered".equals(order.getStatus())) {
                order.setDeliveryDate(LocalDateTime.now());
            }

            orderRepository.save(order);

            return ResponseEntity.ok(Map.of("message", "Order status updated successfully"));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body(Map.of("message", "Internal server error: " + e.getMessage()));
        }
    }

    private OrderDto convertToOrderDto(Order order) {
        OrderDto dto = new OrderDto();
        dto.setOrderId(order.getOrderId());
        dto.setQuantity(order.getQuantity());
        dto.setTotalAmount(order.getTotalAmount());
        dto.setStatus(order.getStatus());
        dto.setPaymentStatus(order.getPaymentStatus());
        dto.setTransactionId(order.getTransactionId());
        dto.setShippingAddress(order.getShippingAddress());
        dto.setOrderDate(order.getOrderDate());
        dto.setDeliveryDate(order.getDeliveryDate());
        dto.setProductId(order.getProduct().getProductId());
        dto.setProductName(order.getProduct().getName());
        dto.setBuyerId(order.getBuyer().getUserId());
        dto.setBuyerName(order.getBuyer().getName());
        return dto;
    }
}
