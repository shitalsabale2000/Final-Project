package com.eagritrade.controller;

import com.eagritrade.dto.BidDto;
import com.eagritrade.dto.CreateBidDto;
import com.eagritrade.dto.UpdateBidStatusDto;
import com.eagritrade.model.Bid;
import com.eagritrade.model.Product;
import com.eagritrade.model.User;
import com.eagritrade.repository.BidRepository;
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
@RequestMapping("/api/Bids")
@CrossOrigin(origins = {"http://localhost:3000", "http://localhost:3001", "http://localhost:5173"})
public class BidController {

    @Autowired
    private BidRepository bidRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private UserRepository userRepository;

    // GET: api/Bids/farmer/my-bids
    @GetMapping("/farmer/my-bids")
    public ResponseEntity<?> getFarmerBids() {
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

            List<Bid> bids = bidRepository.findByProduct_Farmer_UserId(userId);
            List<BidDto> bidDtos = bids.stream().map(this::convertToBidDto).collect(Collectors.toList());

            return ResponseEntity.ok(bidDtos);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body(Map.of("message", "Internal server error: " + e.getMessage()));
        }
    }

    // GET: api/Bids/product/5
    @GetMapping("/product/{productId}")
    public ResponseEntity<?> getBidsForProduct(@PathVariable Long productId) {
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

            Product product = productRepository.findById(productId).orElse(null);
            if (product == null) {
                return ResponseEntity.status(404).body(Map.of("message", "Product not found"));
            }

            if (!product.getFarmer().getUserId().equals(userId)) {
                return ResponseEntity.status(403).body(Map.of("message", "You can only view bids for your own products"));
            }

            List<Bid> bids = bidRepository.findByProduct_ProductId(productId);
            List<BidDto> bidDtos = bids.stream().map(this::convertToBidDto).collect(Collectors.toList());

            return ResponseEntity.ok(bidDtos);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body(Map.of("message", "Internal server error: " + e.getMessage()));
        }
    }

    // GET: api/Bids/my-bids
    @GetMapping("/my-bids")
    public ResponseEntity<?> getMyBids() {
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

            List<Bid> bids = bidRepository.findByBuyer_UserId(userId);
            List<BidDto> bidDtos = bids.stream().map(this::convertToBidDto).collect(Collectors.toList());

            return ResponseEntity.ok(bidDtos);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body(Map.of("message", "Internal server error: " + e.getMessage()));
        }
    }

    // POST: api/Bids
    @PostMapping
    public ResponseEntity<?> createBid(@RequestBody CreateBidDto dto) {
        try {
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            if (auth == null || !auth.isAuthenticated()) {
                return ResponseEntity.status(401).body(Map.of("message", "Unauthorized"));
            }

            Long userId = Long.parseLong(auth.getName());
            User buyer = userRepository.findById(userId).orElse(null);
            
            if (buyer == null || !"Buyer".equals(buyer.getRole())) {
                return ResponseEntity.status(403).body(Map.of("message", "Only buyers can create bids"));
            }

            Product product = productRepository.findById(dto.getProductId()).orElse(null);
            if (product == null) {
                return ResponseEntity.status(404).body(Map.of("message", "Product not found"));
            }

            if (!product.isAvailable()) {
                return ResponseEntity.status(400).body(Map.of("message", "Product is not available for bidding"));
            }

            Bid bid = new Bid();
            bid.setProduct(product);
            bid.setBuyer(buyer);
            bid.setBidAmount(dto.getBidAmount());
            bid.setQuantity(dto.getQuantity());
            bid.setMessage(dto.getMessage());
            bid.setStatus("Pending");
            bid.setCreatedAt(LocalDateTime.now());
            bid.setUpdatedAt(LocalDateTime.now());

            Bid savedBid = bidRepository.save(bid);
            BidDto bidDto = convertToBidDto(savedBid);

            return ResponseEntity.ok(bidDto);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body(Map.of("message", "Internal server error: " + e.getMessage()));
        }
    }

    // PUT: api/Bids/5/status
    @PutMapping("/{id}/status")
    public ResponseEntity<?> updateBidStatus(@PathVariable Long id, @RequestBody UpdateBidStatusDto dto) {
        try {
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            if (auth == null || !auth.isAuthenticated()) {
                return ResponseEntity.status(401).body(Map.of("message", "Unauthorized"));
            }

            Long userId = Long.parseLong(auth.getName());
            User user = userRepository.findById(userId).orElse(null);
            
            if (user == null || !"Farmer".equals(user.getRole())) {
                return ResponseEntity.status(403).body(Map.of("message", "Only farmers can update bid status"));
            }

            Bid bid = bidRepository.findById(id).orElse(null);
            if (bid == null) {
                return ResponseEntity.status(404).body(Map.of("message", "Bid not found"));
            }

            if (!bid.getProduct().getFarmer().getUserId().equals(userId)) {
                return ResponseEntity.status(403).body(Map.of("message", "You can only update bids for your own products"));
            }

            if (!"Accepted".equals(dto.getStatus()) && !"Rejected".equals(dto.getStatus())) {
                return ResponseEntity.status(400).body(Map.of("message", "Status must be Accepted or Rejected"));
            }

            bid.setStatus(dto.getStatus());
            bid.setUpdatedAt(LocalDateTime.now());
            bidRepository.save(bid);

            String message = "Bid " + dto.getStatus().toLowerCase() + " successfully";
            if ("Accepted".equals(dto.getStatus())) {
                message += ". Buyer can now proceed with payment";
            }

            return ResponseEntity.ok(Map.of("message", message));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body(Map.of("message", "Internal server error: " + e.getMessage()));
        }
    }

    private BidDto convertToBidDto(Bid bid) {
        BidDto dto = new BidDto();
        dto.setBidId(bid.getBidId());
        dto.setBidAmount(bid.getBidAmount());
        dto.setQuantity(bid.getQuantity());
        dto.setStatus(bid.getStatus());
        dto.setMessage(bid.getMessage());
        dto.setCreatedAt(bid.getCreatedAt());
        dto.setProductId(bid.getProduct().getProductId());
        dto.setProductName(bid.getProduct().getName());
        dto.setBuyerId(bid.getBuyer().getUserId());
        dto.setBuyerName(bid.getBuyer().getName());
        return dto;
    }
}
