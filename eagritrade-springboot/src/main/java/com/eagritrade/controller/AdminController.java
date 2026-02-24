package com.eagritrade.controller;

import com.eagritrade.dto.UpdateProductDto;
import com.eagritrade.dto.UpdateUserDto;
import com.eagritrade.dto.UpdateOrderStatusDto;
import com.eagritrade.dto.UpdateBidStatusDto;
import com.eagritrade.model.Bid;
import com.eagritrade.model.Order;
import com.eagritrade.model.Product;
import com.eagritrade.model.User;
import com.eagritrade.repository.BidRepository;
import com.eagritrade.repository.OrderRepository;
import com.eagritrade.repository.ProductRepository;
import com.eagritrade.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/Admin")
@CrossOrigin(origins = {"http://localhost:3000", "http://localhost:3001", "http://localhost:5173"})
public class AdminController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private BidRepository bidRepository;

    // Helper method to check if user is admin
    private boolean isAdmin() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()) {
            return false;
        }
        Long userId = Long.parseLong(auth.getName());
        User user = userRepository.findById(userId).orElse(null);
        return user != null && "Admin".equals(user.getRole());
    }

    // ===== USER MANAGEMENT =====

    // GET: api/Admin/users
    @GetMapping("/users")
    public ResponseEntity<?> getAllUsers() {
        try {
            if (!isAdmin()) {
                return ResponseEntity.status(403).body(Map.of("message", "Admin access required"));
            }
            List<User> users = userRepository.findAll();
            List<Map<String, Object>> userList = users.stream().map(u -> {
                Map<String, Object> userMap = new HashMap<>();
                userMap.put("userId", u.getUserId());
                userMap.put("name", u.getName());
                userMap.put("email", u.getEmail());
                userMap.put("phone", u.getPhone());
                userMap.put("address", u.getAddress());
                userMap.put("role", u.getRole());
                userMap.put("isActive", u.isActive());
                userMap.put("createdAt", u.getCreatedAt());
                return userMap;
            }).collect(Collectors.toList());

            return ResponseEntity.ok(userList);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body(Map.of("message", "Internal server error: " + e.getMessage()));
        }
    }

    // PUT: api/Admin/users/5
    @PutMapping("/users/{id}")
    public ResponseEntity<?> updateUser(@PathVariable Long id, @RequestBody UpdateUserDto dto) {
        try { 
            if (!isAdmin()) {
                return ResponseEntity.status(403).body(Map.of("message", "Admin access required"));
            }

            User user = userRepository.findById(id).orElse(null);
            if (user == null) {
                return ResponseEntity.status(404).body(Map.of("message", "User not found"));
            }

            if (dto.getName() != null) user.setName(dto.getName());
            if (dto.getEmail() != null) user.setEmail(dto.getEmail());
            if (dto.getPhone() != null) user.setPhone(dto.getPhone());
            if (dto.getAddress() != null) user.setAddress(dto.getAddress());
            if (dto.getRole() != null) user.setRole(dto.getRole());
            if (dto.getIsActive() != null) user.setIsActive(dto.getIsActive());

            user.setUpdatedAt(LocalDateTime.now());
            userRepository.save(user);

            return ResponseEntity.ok(Map.of("message", "User updated successfully"));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body(Map.of("message", "Internal server error: " + e.getMessage()));
        }
    }

    // DELETE: api/Admin/users/5
    @DeleteMapping("/users/{id}")
    public ResponseEntity<?> deleteUser(@PathVariable Long id) {
        try {
            if (!isAdmin()) {
                return ResponseEntity.status(403).body(Map.of("message", "Admin access required"));
            }

            User user = userRepository.findById(id).orElse(null);
            if (user == null) {
                return ResponseEntity.status(404).body(Map.of("message", "User not found"));
            }

            if ("Admin".equals(user.getRole())) {
                return ResponseEntity.status(400).body(Map.of("message", "Cannot delete admin users"));
            }

            userRepository.delete(user);
            return ResponseEntity.ok(Map.of("message", "User deleted successfully"));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body(Map.of("message", "Internal server error: " + e.getMessage()));
        }
    }

    // ===== ORDER MANAGEMENT =====

    // GET: api/Admin/orders
    @GetMapping("/orders")
    public ResponseEntity<?> getAllOrders() {
        try {
            if (!isAdmin()) {
                return ResponseEntity.status(403).body(Map.of("message", "Admin access required"));
            }

            List<Order> orders = orderRepository.findAll();
            List<Map<String, Object>> orderList = orders.stream().map(o -> {
                Map<String, Object> orderMap = new HashMap<>();
                orderMap.put("orderId", o.getOrderId());
                orderMap.put("quantity", o.getQuantity());
                orderMap.put("totalAmount", o.getTotalAmount());
                orderMap.put("status", o.getStatus());
                orderMap.put("paymentStatus", o.getPaymentStatus());
                orderMap.put("orderDate", o.getOrderDate());
                orderMap.put("deliveryDate", o.getDeliveryDate());
                orderMap.put("productId", o.getProduct().getProductId());
                orderMap.put("productName", o.getProduct().getName());
                orderMap.put("buyerId", o.getBuyer().getUserId());
                orderMap.put("buyerName", o.getBuyer().getName());
                orderMap.put("buyerEmail", o.getBuyer().getEmail());
                orderMap.put("farmerId", o.getProduct().getFarmer().getUserId());
                orderMap.put("farmerName", o.getProduct().getFarmer().getName());
                return orderMap;
            }).collect(Collectors.toList());

            return ResponseEntity.ok(orderList);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body(Map.of("message", "Internal server error: " + e.getMessage()));
        }
    }

    // PUT: api/Admin/orders/5
    @PutMapping("/orders/{id}")
    public ResponseEntity<?> updateOrder(@PathVariable Long id, @RequestBody UpdateOrderStatusDto dto) {
        try {
            if (!isAdmin()) {
                return ResponseEntity.status(403).body(Map.of("message", "Admin access required"));
            }

            Order order = orderRepository.findById(id).orElse(null);
            if (order == null) {
                return ResponseEntity.status(404).body(Map.of("message", "Order not found"));
            }

            if (dto.getStatus() != null) {
                order.setStatus(dto.getStatus());
            }

            if ("Delivered".equals(dto.getStatus())) {
                order.setDeliveryDate(LocalDateTime.now());
            }

            order.setUpdatedAt(LocalDateTime.now());
            orderRepository.save(order);

            return ResponseEntity.ok(Map.of("message", "Order updated successfully"));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body(Map.of("message", "Internal server error: " + e.getMessage()));
        }
    }

    // DELETE: api/Admin/orders/5
    @DeleteMapping("/orders/{id}")
    public ResponseEntity<?> deleteOrder(@PathVariable Long id) {
        try {
            if (!isAdmin()) {
                return ResponseEntity.status(403).body(Map.of("message", "Admin access required"));
            }

            Order order = orderRepository.findById(id).orElse(null);
            if (order == null) {
                return ResponseEntity.status(404).body(Map.of("message", "Order not found"));
            }

            orderRepository.delete(order);
            return ResponseEntity.ok(Map.of("message", "Order deleted successfully"));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body(Map.of("message", "Internal server error: " + e.getMessage()));
        }
    }

    // ===== BID MANAGEMENT =====

    // GET: api/Admin/bids
    @GetMapping("/bids")
    public ResponseEntity<?> getAllBids() {
        try {
            if (!isAdmin()) {
                return ResponseEntity.status(403).body(Map.of("message", "Admin access required"));
            }

            List<Bid> bids = bidRepository.findAll();
            List<Map<String, Object>> bidList = bids.stream().map(b -> {
                Map<String, Object> bidMap = new HashMap<>();
                bidMap.put("bidId", b.getBidId());
                bidMap.put("bidAmount", b.getBidAmount());
                bidMap.put("quantity", b.getQuantity());
                bidMap.put("status", b.getStatus());
                bidMap.put("message", b.getMessage());
                bidMap.put("createdAt", b.getCreatedAt());
                bidMap.put("productId", b.getProduct().getProductId());
                bidMap.put("productName", b.getProduct().getName());
                bidMap.put("buyerId", b.getBuyer().getUserId());
                bidMap.put("buyerName", b.getBuyer().getName());
                bidMap.put("buyerEmail", b.getBuyer().getEmail());
                bidMap.put("farmerId", b.getProduct().getFarmer().getUserId());
                bidMap.put("farmerName", b.getProduct().getFarmer().getName());
                return bidMap;
            }).collect(Collectors.toList());

            return ResponseEntity.ok(bidList);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body(Map.of("message", "Internal server error: " + e.getMessage()));
        }
    }

    // PUT: api/Admin/bids/5
    @PutMapping("/bids/{id}")
    public ResponseEntity<?> updateBid(@PathVariable Long id, @RequestBody UpdateBidStatusDto dto) {
        try {
            if (!isAdmin()) {
                return ResponseEntity.status(403).body(Map.of("message", "Admin access required"));
            }

            Bid bid = bidRepository.findById(id).orElse(null);
            if (bid == null) {
                return ResponseEntity.status(404).body(Map.of("message", "Bid not found"));
            }

            bid.setStatus(dto.getStatus());
            bid.setUpdatedAt(LocalDateTime.now());
            bidRepository.save(bid);

            return ResponseEntity.ok(Map.of("message", "Bid updated successfully"));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body(Map.of("message", "Internal server error: " + e.getMessage()));
        }
    }

    // DELETE: api/Admin/bids/5
    @DeleteMapping("/bids/{id}")
    public ResponseEntity<?> deleteBid(@PathVariable Long id) {
        try {
            if (!isAdmin()) {
                return ResponseEntity.status(403).body(Map.of("message", "Admin access required"));
            }

            Bid bid = bidRepository.findById(id).orElse(null);
            if (bid == null) {
                return ResponseEntity.status(404).body(Map.of("message", "Bid not found"));
            }

            bidRepository.delete(bid);
            return ResponseEntity.ok(Map.of("message", "Bid deleted successfully"));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body(Map.of("message", "Internal server error: " + e.getMessage()));
        }
    }

    // ===== PRODUCT MANAGEMENT =====

    // GET: api/Admin/products
    @GetMapping("/products")
    public ResponseEntity<?> getAllProducts() {
        try {
            if (!isAdmin()) {
                return ResponseEntity.status(403).body(Map.of("message", "Admin access required"));
            }

            List<Product> products = productRepository.findAll();
            List<Map<String, Object>> productList = products.stream().map(p -> {
                Map<String, Object> productMap = new HashMap<>();
                productMap.put("productId", p.getProductId());
                productMap.put("name", p.getName());
                productMap.put("description", p.getDescription());
                productMap.put("category", p.getCategory());
                productMap.put("price", p.getPrice());
                productMap.put("quantity", p.getQuantity());
                productMap.put("unit", p.getUnit());
                productMap.put("isAvailable", p.isAvailable());
                productMap.put("imageUrl", p.getImageUrl());
                productMap.put("createdAt", p.getCreatedAt());
                productMap.put("updatedAt", p.getUpdatedAt());
                productMap.put("farmerId", p.getFarmer().getUserId());
                productMap.put("farmerName", p.getFarmer().getName());
                productMap.put("farmerEmail", p.getFarmer().getEmail());
                return productMap;
            }).collect(Collectors.toList());

            return ResponseEntity.ok(productList);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body(Map.of("message", "Internal server error: " + e.getMessage()));
        }
    }

    // PUT: api/Admin/products/5
    @PutMapping("/products/{id}")
    public ResponseEntity<?> updateProduct(@PathVariable Long id, @RequestBody UpdateProductDto dto) {
        try {
            if (!isAdmin()) {
                return ResponseEntity.status(403).body(Map.of("message", "Admin access required"));
            }

            Product product = productRepository.findById(id).orElse(null);
            if (product == null) {
                return ResponseEntity.status(404).body(Map.of("message", "Product not found"));
            }

            if (dto.getName() != null && !dto.getName().isEmpty()) product.setName(dto.getName());
            if (dto.getDescription() != null && !dto.getDescription().isEmpty()) product.setDescription(dto.getDescription());
            if (dto.getCategory() != null && !dto.getCategory().isEmpty()) product.setCategory(dto.getCategory());
            if (dto.getPrice() != null) product.setPrice(dto.getPrice());
            if (dto.getQuantity() != null) product.setQuantity(dto.getQuantity());
            if (dto.getUnit() != null && !dto.getUnit().isEmpty()) product.setUnit(dto.getUnit());
            if (dto.getIsAvailable() != null) product.setAvailable(dto.getIsAvailable());
            if (dto.getImageUrl() != null && !dto.getImageUrl().isEmpty()) product.setImageUrl(dto.getImageUrl());

            product.setUpdatedAt(LocalDateTime.now());
            productRepository.save(product);

            return ResponseEntity.ok(Map.of("message", "Product updated successfully"));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body(Map.of("message", "Internal server error: " + e.getMessage()));
        }
    }

    // DELETE: api/Admin/products/5
    @DeleteMapping("/products/{id}")
    public ResponseEntity<?> deleteProduct(@PathVariable Long id) {
        try {
            if (!isAdmin()) {
                return ResponseEntity.status(403).body(Map.of("message", "Admin access required"));
            }

            Product product = productRepository.findById(id).orElse(null);
            if (product == null) {
                return ResponseEntity.status(404).body(Map.of("message", "Product not found"));
            }

            productRepository.delete(product);
            return ResponseEntity.ok(Map.of("message", "Product deleted successfully"));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body(Map.of("message", "Internal server error: " + e.getMessage()));
        }
    }

    // ===== STATISTICS =====

    // GET: api/Admin/statistics
    @GetMapping("/statistics")
    public ResponseEntity<?> getStatistics() {
        try {
            if (!isAdmin()) {
                return ResponseEntity.status(403).body(Map.of("message", "Admin access required"));
            }

            long totalUsers = userRepository.count();
            long totalFarmers = userRepository.findAll().stream().filter(u -> "Farmer".equals(u.getRole())).count();
            long totalBuyers = userRepository.findAll().stream().filter(u -> "Buyer".equals(u.getRole())).count();
            long totalProducts = productRepository.count();
            long totalOrders = orderRepository.count();
            long totalBids = bidRepository.count();
            long pendingBids = bidRepository.findAll().stream().filter(b -> "Pending".equals(b.getStatus())).count();
            long activeOrders = orderRepository.findAll().stream()
                    .filter(o -> !"Delivered".equals(o.getStatus()) && !"Cancelled".equals(o.getStatus()))
                    .count();

            Map<String, Object> stats = new HashMap<>();
            stats.put("TotalUsers", totalUsers);
            stats.put("TotalFarmers", totalFarmers);
            stats.put("TotalBuyers", totalBuyers);
            stats.put("TotalProducts", totalProducts);
            stats.put("TotalOrders", totalOrders);
            stats.put("TotalBids", totalBids);
            stats.put("PendingBids", pendingBids);
            stats.put("ActiveOrders", activeOrders);

            return ResponseEntity.ok(stats);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body(Map.of("message", "Internal server error: " + e.getMessage()));
        }
    }
}
