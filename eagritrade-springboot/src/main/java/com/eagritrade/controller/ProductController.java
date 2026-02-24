package com.eagritrade.controller;

import com.eagritrade.model.Product;
import com.eagritrade.model.User;
import com.eagritrade.repository.ProductRepository;
import com.eagritrade.repository.UserRepository;
import com.eagritrade.security.JwtTokenProvider;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/Products")
@CrossOrigin(origins = {"http://localhost:3000", "http://localhost:3001", "http://localhost:5173"})
public class ProductController {

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private JwtTokenProvider tokenProvider;

    // Get all available products
    @GetMapping
    public ResponseEntity<?> getAllProducts() {
        try {
            List<Product> products = productRepository.findByIsAvailableTrue();
            return ResponseEntity.ok(products);
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body(Map.of("message", "Failed to fetch products: " + e.getMessage()));
        }
    }

    // Get product by ID
    @GetMapping("/{id}")
    public ResponseEntity<?> getProductById(@PathVariable Long id) {
        try {
            Product product = productRepository.findById(id).orElse(null);
            if (product == null) {
                return ResponseEntity.status(404)
                        .body(Map.of("message", "Product not found"));
            }
            return ResponseEntity.ok(product);
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body(Map.of("message", "Failed to fetch product: " + e.getMessage()));
        }
    }

    // Get products by farmer ID
    @GetMapping("/farmer/{farmerId}")
    public ResponseEntity<?> getProductsByFarmer(@PathVariable Long farmerId) {
        try {
            List<Product> products = productRepository.findByFarmer_UserId(farmerId);
            return ResponseEntity.ok(products);
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body(Map.of("message", "Failed to fetch farmer products: " + e.getMessage()));
        }
    }

    // Get authenticated farmer's products
    @GetMapping("/farmer/my-products")
    public ResponseEntity<?> getMyProducts() {
        try {
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            if (auth == null || !auth.isAuthenticated()) {
                return ResponseEntity.status(401)
                        .body(Map.of("message", "Unauthorized"));
            }

            Long userId = Long.parseLong(auth.getName());
            List<Product> products = productRepository.findByFarmer_UserId(userId);
            return ResponseEntity.ok(products);
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body(Map.of("message", "Failed to fetch your products: " + e.getMessage()));
        }
    }

    // Create new product (Farmer only)
    @PostMapping
    public ResponseEntity<?> createProduct(@Valid @RequestBody Map<String, Object> productData) {
        try {
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            if (auth == null || !auth.isAuthenticated()) {
                return ResponseEntity.status(401)
                        .body(Map.of("message", "Unauthorized"));
            }

            Long userId = Long.parseLong(auth.getName());
            User farmer = userRepository.findById(userId).orElse(null);
            
            if (farmer == null || !"Farmer".equals(farmer.getRole())) {
                return ResponseEntity.status(403)
                        .body(Map.of("message", "Only farmers can create products"));
            }

            Product product = new Product();
            product.setName((String) productData.get("name"));
            product.setDescription((String) productData.get("description"));
            product.setCategory((String) productData.get("category"));
            
            Object priceObj = productData.get("price");
            if (priceObj instanceof Number) {
                product.setPrice(BigDecimal.valueOf(((Number) priceObj).doubleValue()));
            } else {
                product.setPrice(new BigDecimal(priceObj.toString()));
            }
            
            product.setQuantity(((Number) productData.get("quantity")).intValue());
            product.setUnit((String) productData.get("unit"));
            product.setImageUrl((String) productData.get("imageUrl"));
            product.setAvailable(true);
            product.setFarmer(farmer);

            Product savedProduct = productRepository.save(product);
            return ResponseEntity.ok(savedProduct);
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body(Map.of("message", "Failed to create product: " + e.getMessage()));
        }
    }

    // Update product (Farmer only - own products)
    @PutMapping("/{id}")
    public ResponseEntity<?> updateProduct(@PathVariable Long id, @Valid @RequestBody Map<String, Object> productData) {
        try {
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            if (auth == null || !auth.isAuthenticated()) {
                return ResponseEntity.status(401)
                        .body(Map.of("message", "Unauthorized"));
            }

            Long userId = Long.parseLong(auth.getName());
            Product product = productRepository.findById(id).orElse(null);

            if (product == null) {
                return ResponseEntity.status(404)
                        .body(Map.of("message", "Product not found"));
            }

            if (!product.getFarmer().getUserId().equals(userId)) {
                return ResponseEntity.status(403)
                        .body(Map.of("message", "You can only update your own products"));
            }

            if (productData.containsKey("name")) {
                product.setName((String) productData.get("name"));
            }
            if (productData.containsKey("description")) {
                product.setDescription((String) productData.get("description"));
            }
            if (productData.containsKey("category")) {
                product.setCategory((String) productData.get("category"));
            }
            if (productData.containsKey("price")) {
                Object priceObj = productData.get("price");
                if (priceObj instanceof Number) {
                    product.setPrice(BigDecimal.valueOf(((Number) priceObj).doubleValue()));
                } else {
                    product.setPrice(new BigDecimal(priceObj.toString()));
                }
            }
            if (productData.containsKey("quantity")) {
                product.setQuantity(((Number) productData.get("quantity")).intValue());
            }
            if (productData.containsKey("unit")) {
                product.setUnit((String) productData.get("unit"));
            }
            if (productData.containsKey("imageUrl")) {
                product.setImageUrl((String) productData.get("imageUrl"));
            }
            if (productData.containsKey("isAvailable")) {
                product.setAvailable((Boolean) productData.get("isAvailable"));
            }

            Product updatedProduct = productRepository.save(product);
            return ResponseEntity.ok(updatedProduct);
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body(Map.of("message", "Failed to update product: " + e.getMessage()));
        }
    }

    // Delete product (Farmer only - own products)
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteProduct(@PathVariable Long id) {
        try {
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            if (auth == null || !auth.isAuthenticated()) {
                return ResponseEntity.status(401)
                        .body(Map.of("message", "Unauthorized"));
            }

            Long userId = Long.parseLong(auth.getName());
            Product product = productRepository.findById(id).orElse(null);

            if (product == null) {
                return ResponseEntity.status(404)
                        .body(Map.of("message", "Product not found"));
            }

            if (!product.getFarmer().getUserId().equals(userId)) {
                return ResponseEntity.status(403)
                        .body(Map.of("message", "You can only delete your own products"));
            }

            productRepository.delete(product);
            return ResponseEntity.ok(Map.of("message", "Product deleted successfully"));
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body(Map.of("message", "Failed to delete product: " + e.getMessage()));
        }
    }
}
