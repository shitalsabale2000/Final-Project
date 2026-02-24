package com.eagritrade.controller;

import com.eagritrade.dto.CompletePaymentDto;
import com.eagritrade.dto.InitiatePaymentDto;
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

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/Payment")
@CrossOrigin(origins = {"http://localhost:3000", "http://localhost:3001", "http://localhost:5173"})
public class PaymentController {

    @Autowired
    private BidRepository bidRepository;

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private UserRepository userRepository;

    // POST: api/Payment/initiate
    @PostMapping("/initiate")
    public ResponseEntity<?> initiatePayment(@RequestBody InitiatePaymentDto dto) {
        try {
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            if (auth == null || !auth.isAuthenticated()) {
                return ResponseEntity.status(401).body(Map.of("message", "Unauthorized"));
            }

            Long userId = Long.parseLong(auth.getName());
            User buyer = userRepository.findById(userId).orElse(null);
            
            if (buyer == null || !"Buyer".equals(buyer.getRole())) {
                return ResponseEntity.status(403).body(Map.of("message", "Only buyers can initiate payments"));
            }

            // Payment for accepted bid
            if (dto.getBidId() != null) {
                Bid bid = bidRepository.findById(dto.getBidId()).orElse(null);
                if (bid == null) {
                    return ResponseEntity.status(404).body(Map.of("message", "Bid not found"));
                }

                if (!bid.getBuyer().getUserId().equals(userId)) {
                    return ResponseEntity.status(403).body(Map.of("message", "You can only pay for your own bids"));
                }

                if (!"Accepted".equals(bid.getStatus())) {
                    return ResponseEntity.status(400).body(Map.of("message", "Bid must be accepted before payment"));
                }

                // Check if order already exists for this bid
                Optional<Order> existingOrder = orderRepository.findByBid_BidId(bid.getBidId());
                if (existingOrder.isPresent()) {
                    return ResponseEntity.status(400).body(Map.of("message", "Order already exists for this bid"));
                }

                Map<String, Object> response = new HashMap<>();
                response.put("PaymentId", UUID.randomUUID().toString());
                response.put("Amount", bid.getBidAmount().multiply(BigDecimal.valueOf(bid.getQuantity())));
                response.put("ProductName", bid.getProduct().getName());
                response.put("Quantity", bid.getQuantity());
                response.put("BidId", bid.getBidId());
                response.put("ProductId", bid.getProduct().getProductId());
                response.put("Message", "Payment initiated successfully");

                return ResponseEntity.ok(response);
            }
            // Direct order payment
            else if (dto.getProductId() != null) {
                Product product = productRepository.findById(dto.getProductId()).orElse(null);
                if (product == null) {
                    return ResponseEntity.status(404).body(Map.of("message", "Product not found"));
                }

                if (!product.isAvailable()) {
                    return ResponseEntity.status(400).body(Map.of("message", "Product is not available"));
                }

                if (dto.getQuantity() == null || dto.getQuantity() <= 0 || dto.getQuantity() > product.getQuantity()) {
                    return ResponseEntity.status(400).body(Map.of("message", "Invalid quantity"));
                }

                Map<String, Object> response = new HashMap<>();
                response.put("PaymentId", UUID.randomUUID().toString());
                response.put("Amount", product.getPrice().multiply(BigDecimal.valueOf(dto.getQuantity())));
                response.put("ProductName", product.getName());
                response.put("Quantity", dto.getQuantity());
                response.put("ProductId", product.getProductId());
                response.put("Message", "Payment initiated successfully");

                return ResponseEntity.ok(response);
            }
            else {
                return ResponseEntity.status(400).body(Map.of("message", "Either BidId or ProductId must be provided"));
            }
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body(Map.of("message", "Internal server error: " + e.getMessage()));
        }
    }

    // POST: api/Payment/complete
    @PostMapping("/complete")
    public ResponseEntity<?> completePayment(@RequestBody CompletePaymentDto dto) {
        try {
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            if (auth == null || !auth.isAuthenticated()) {
                return ResponseEntity.status(401).body(Map.of("message", "Unauthorized"));
            }

            Long userId = Long.parseLong(auth.getName());
            User buyer = userRepository.findById(userId).orElse(null);
            
            if (buyer == null || !"Buyer".equals(buyer.getRole())) {
                return ResponseEntity.status(403).body(Map.of("message", "Only buyers can complete payments"));
            }

            Order order;

            // Complete payment for bid
            if (dto.getBidId() != null) {
                Bid bid = bidRepository.findById(dto.getBidId()).orElse(null);
                if (bid == null) {
                    return ResponseEntity.status(404).body(Map.of("message", "Bid not found"));
                }

                if (!bid.getBuyer().getUserId().equals(userId)) {
                    return ResponseEntity.status(403).body(Map.of("message", "You can only pay for your own bids"));
                }

                if (!"Accepted".equals(bid.getStatus())) {
                    return ResponseEntity.status(400).body(Map.of("message", "Bid must be accepted"));
                }

                // Check if order already exists
                Optional<Order> existingOrder = orderRepository.findByBid_BidId(bid.getBidId());
                if (existingOrder.isPresent()) {
                    return ResponseEntity.status(400).body(Map.of("message", "Order already exists for this bid"));
                }

                // Create order after successful payment
                order = new Order();
                order.setProduct(bid.getProduct());
                order.setBuyer(bid.getBuyer());
                order.setBid(bid);
                order.setQuantity(bid.getQuantity());
                order.setTotalAmount(bid.getBidAmount().multiply(BigDecimal.valueOf(bid.getQuantity())));
                order.setStatus("Confirmed");
                order.setPaymentStatus("Completed");
                order.setTransactionId(dto.getTransactionId());
                order.setShippingAddress(dto.getShippingAddress());
                order.setOrderDate(LocalDateTime.now());
                order.setUpdatedAt(LocalDateTime.now());

                orderRepository.save(order);
            }
            // Complete payment for direct order
            else if (dto.getProductId() != null) {
                Product product = productRepository.findById(dto.getProductId()).orElse(null);
                if (product == null) {
                    return ResponseEntity.status(404).body(Map.of("message", "Product not found"));
                }

                if (!product.isAvailable()) {
                    return ResponseEntity.status(400).body(Map.of("message", "Product is not available"));
                }

                if (dto.getQuantity() == null || dto.getQuantity() <= 0 || dto.getQuantity() > product.getQuantity()) {
                    return ResponseEntity.status(400).body(Map.of("message", "Invalid quantity"));
                }

                // Create order after successful payment
                order = new Order();
                order.setProduct(product);
                order.setBuyer(buyer);
                order.setQuantity(dto.getQuantity());
                order.setTotalAmount(product.getPrice().multiply(BigDecimal.valueOf(dto.getQuantity())));
                order.setStatus("Confirmed");
                order.setPaymentStatus("Completed");
                order.setTransactionId(dto.getTransactionId());
                order.setShippingAddress(dto.getShippingAddress());
                order.setOrderDate(LocalDateTime.now());
                order.setUpdatedAt(LocalDateTime.now());

                orderRepository.save(order);
            }
            else {
                return ResponseEntity.status(400).body(Map.of("message", "Either BidId or ProductId must be provided"));
            }

            Map<String, Object> response = new HashMap<>();
            response.put("OrderId", order.getOrderId());
            response.put("TransactionId", order.getTransactionId());
            response.put("Status", order.getStatus());
            response.put("PaymentStatus", order.getPaymentStatus());
            response.put("Message", "Payment completed and order created successfully");

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body(Map.of("message", "Internal server error: " + e.getMessage()));
        }
    }

    // GET: api/Payment/pending-payments
    @GetMapping("/pending-payments")
    public ResponseEntity<?> getPendingPayments() {
        try {
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            if (auth == null || !auth.isAuthenticated()) {
                return ResponseEntity.status(401).body(Map.of("message", "Unauthorized"));
            }

            Long userId = Long.parseLong(auth.getName());
            User buyer = userRepository.findById(userId).orElse(null);
            
            if (buyer == null || !"Buyer".equals(buyer.getRole())) {
                return ResponseEntity.status(403).body(Map.of("message", "Only buyers can view pending payments"));
            }

            // Get accepted bids without orders (pending payment)
            List<Bid> acceptedBids = bidRepository.findByBuyer_UserId(userId).stream()
                    .filter(bid -> "Accepted".equals(bid.getStatus()))
                    .filter(bid -> !orderRepository.findByBid_BidId(bid.getBidId()).isPresent())
                    .collect(Collectors.toList());

            List<Map<String, Object>> pendingPayments = acceptedBids.stream().map(bid -> {
                Map<String, Object> payment = new HashMap<>();
                payment.put("Type", "Bid");
                payment.put("BidId", bid.getBidId());
                payment.put("ProductId", bid.getProduct().getProductId());
                payment.put("ProductName", bid.getProduct().getName());
                payment.put("Quantity", bid.getQuantity());
                payment.put("Amount", bid.getBidAmount().multiply(BigDecimal.valueOf(bid.getQuantity())));
                payment.put("CreatedAt", bid.getCreatedAt());
                payment.put("Message", "Payment pending for accepted bid");
                return payment;
            }).collect(Collectors.toList());

            return ResponseEntity.ok(pendingPayments);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body(Map.of("message", "Internal server error: " + e.getMessage()));
        }
    }
}
